package com.jobguard.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobguard.config.RiskProperties;
import com.jobguard.dto.request.Requests.VerifyJobRequest;
import com.jobguard.dto.response.Responses.ExternalJobResponse;
import com.jobguard.dto.response.Responses.IndicatorDto;
import com.jobguard.entity.ExternalJob;
import com.jobguard.entity.User;
import com.jobguard.entity.VerificationReport;
import com.jobguard.enums.RiskLevel;
import com.jobguard.enums.VerificationStatus;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.ExternalJobRepository;
import com.jobguard.repository.RecruiterProfileRepository;
import com.jobguard.repository.VerificationReportRepository;
import com.jobguard.util.RiskCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** The core of JobGuard: gathers facts about a submitted advert and runs the rule-based risk engine. */
@Service
@Transactional
public class JobVerificationService {
    private static final Set<String> FREE_EMAIL_DOMAINS = Set.of(
            "gmail.com", "yahoo.com", "yahoo.in", "outlook.com", "hotmail.com", "rediffmail.com", "live.com",
            "icloud.com", "proton.me", "protonmail.com", "aol.com", "mail.com");

    private final ExternalJobRepository externalJobs;
    private final VerificationReportRepository reports;
    private final RecruiterProfileRepository recruiters;
    private final RiskProperties props;
    private final ObjectMapper json;
    private final CurrentUser current;
    private final AuditService audit;
    private final Mapper mapper;

    public JobVerificationService(ExternalJobRepository externalJobs, VerificationReportRepository reports,
                                  RecruiterProfileRepository recruiters, RiskProperties props, ObjectMapper json,
                                  CurrentUser current, AuditService audit, Mapper mapper) {
        this.externalJobs = externalJobs; this.reports = reports; this.recruiters = recruiters; this.props = props;
        this.json = json; this.current = current; this.audit = audit; this.mapper = mapper;
    }

    public ExternalJobResponse verify(VerifyJobRequest r) {
        User u = current.get();
        ExternalJob e = new ExternalJob();
        e.setUser(u);
        e.setJobUrl(trim(r.jobUrl()));
        e.setCompanyName(r.companyName().trim());
        e.setJobTitle(r.jobTitle().trim());
        e.setLocation(trim(r.location()));
        e.setSalary(trim(r.salary()));
        e.setRecruiterEmail(trim(r.recruiterEmail()) == null ? null : r.recruiterEmail().trim().toLowerCase());
        e.setJobSource(r.jobSource());
        e.setDescription(trim(r.description()));
        e.setFeeRequested(r.feeRequested());
        e.setFeeDetails(trim(r.feeDetails()));
        externalJobs.save(e);
        VerificationReport rep = runCheck(e);
        audit.log(u, "JOB_VERIFIED", "ExternalJob", e.getId(), "Score " + rep.getRiskScore() + " (" + rep.getRiskLevel() + ")");
        return mapper.externalJob(e, rep, List.of(rep));
    }

    /** Runs a fresh check on the same advert; older reports are kept as history. */
    public ExternalJobResponse recheck(Long externalJobId) {
        User u = current.get();
        ExternalJob e = owned(externalJobId, u);
        VerificationReport rep = runCheck(e);
        audit.log(u, "JOB_RECHECKED", "ExternalJob", e.getId(), "Score " + rep.getRiskScore() + " (" + rep.getRiskLevel() + ")");
        return detail(e);
    }

    public List<ExternalJobResponse> history() {
        User u = current.get();
        List<ExternalJobResponse> out = new ArrayList<>();
        for (ExternalJob e : externalJobs.findByUserIdOrderBySubmittedAtDesc(u.getId())) {
            out.add(mapper.externalJob(e, reports.findFirstByExternalJobIdOrderByCreatedAtDesc(e.getId()).orElse(null), null));
        }
        return out;
    }

    @Transactional(readOnly = true)
    public ExternalJobResponse get(Long id) {
        return detail(owned(id, current.get()));
    }

    private ExternalJobResponse detail(ExternalJob e) {
        List<VerificationReport> all = reports.findByExternalJobIdOrderByCreatedAtDesc(e.getId());
        return mapper.externalJob(e, all.isEmpty() ? null : all.get(0), all);
    }

    private ExternalJob owned(Long id, User u) {
        // Filtering by the logged-in user's id means other people's records look like "not found".
        return externalJobs.findByIdAndUserId(id, u.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Verification record not found."));
    }

    private VerificationReport runCheck(ExternalJob e) {
        String email = e.getRecruiterEmail();
        boolean recruiterVerified = false;
        if (email != null && email.contains("@")) {
            String domain = email.substring(email.indexOf('@') + 1);
            recruiterVerified = recruiters.existsByOfficialEmailIgnoreCaseAndVerificationStatus(email, VerificationStatus.APPROVED)
                    || (!FREE_EMAIL_DOMAINS.contains(domain)
                        && recruiters.existsByOfficialEmailEndingWithIgnoreCaseAndVerificationStatus("@" + domain, VerificationStatus.APPROVED));
        }
        boolean companyConfirmed = recruiters.existsByCompanyNameIgnoreCaseAndVerificationStatus(e.getCompanyName(), VerificationStatus.APPROVED);
        boolean duplicate = externalJobs.countDuplicates(e.getId(), e.getJobUrl() == null ? "" : e.getJobUrl(),
                e.getCompanyName(), e.getJobTitle()) > 0;
        List<String> phrases = RiskCalculator.findSuspiciousPhrases(e.getDescription(), e.getFeeDetails(), e.getJobTitle());

        RiskCalculator.Result res = RiskCalculator.evaluate(
                new RiskCalculator.Facts(recruiterVerified, companyConfirmed, e.isFeeRequested(), phrases, duplicate), props);

        List<IndicatorDto> dtos = res.indicators().stream()
                .map(i -> new IndicatorDto(i.code(), i.title(), i.points(), i.explanation())).toList();
        VerificationReport rep = new VerificationReport();
        rep.setExternalJob(e);
        rep.setRiskScore(res.score());
        rep.setRiskLevel(res.level());
        rep.setVerificationStatus(RiskCalculator.statusFor(res.level()));
        try {
            rep.setIndicatorsJson(json.writeValueAsString(dtos));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Could not serialise indicators", ex);
        }
        rep.setExplanation(buildExplanation(res));
        rep.setRecommendations(String.join("\n", RiskCalculator.recommendations(res)));
        return reports.save(rep);
    }

    private static String buildExplanation(RiskCalculator.Result res) {
        if (res.indicators().isEmpty()) {
            return "No warning indicators were triggered by the information you provided. " + RiskCalculator.DISCLAIMER;
        }
        StringBuilder sb = new StringBuilder("Risk score " + res.score() + "/100 (" + res.level() + "). "
                + res.indicators().size() + " warning indicator(s) triggered: ");
        for (int i = 0; i < res.indicators().size(); i++) {
            RiskCalculator.Indicator ind = res.indicators().get(i);
            sb.append(ind.title()).append(" (+").append(ind.points()).append(")");
            if (i < res.indicators().size() - 1) sb.append("; ");
        }
        return sb.append(". ").append(RiskCalculator.DISCLAIMER).toString();
    }

    private static String trim(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
