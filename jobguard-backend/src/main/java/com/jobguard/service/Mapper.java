package com.jobguard.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobguard.dto.response.Responses.*;
import com.jobguard.entity.*;
import com.jobguard.enums.VerificationStatus;
import com.jobguard.util.RiskCalculator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Entity -> DTO conversion. Always call inside a @Transactional service so lazy relations load. */
@Component
public class Mapper {
    private final ObjectMapper json;

    public Mapper(ObjectMapper json) { this.json = json; }

    public UserResponse user(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isEnabled(), u.getCreatedAt());
    }

    public CandidateProfileResponse candidate(CandidateProfile p) {
        return new CandidateProfileResponse(p.getId(), p.getUser().getFullName(), p.getUser().getEmail(), p.getPhone(),
                p.getLocation(), p.getSkills(), p.getEducation(), p.getExperienceYears(),
                p.getResumeOriginalName(), p.getResumeFile() != null);
    }

    public List<DocumentInfo> documents(RecruiterProfile p) {
        List<DocumentInfo> out = new ArrayList<>();
        if (p.getDocumentPaths() == null || p.getDocumentPaths().isBlank()) return out;
        Arrays.stream(p.getDocumentPaths().split("\n")).filter(s -> s.contains("|")).forEach(line -> {
            String[] parts = line.split("\\|", 2);
            out.add(new DocumentInfo(parts[0], parts[1]));
        });
        return out;
    }

    public CompanyResponse company(RecruiterProfile p) {
        User u = p.getUser();
        return new CompanyResponse(p.getId(), u.getId(), u.getFullName(), u.getEmail(), p.getCompanyName(),
                p.getCompanyWebsite(), p.getOfficialEmail(), p.getRegistrationNumber(), p.getAbout(),
                p.getVerificationStatus(), p.getAdminRemarks(), p.getVerifiedAt(), documents(p), u.isEnabled(), p.getCreatedAt());
    }

    /** privateView adds admin remarks and applicant count (recruiter/admin screens only). */
    public JobResponse job(Job j, boolean privateView, Long applicants) {
        RecruiterProfile r = j.getRecruiter();
        return new JobResponse(j.getId(), j.getTitle(), j.getDescription(), j.getLocation(), j.getSalaryRange(),
                j.getJobType(), j.getStatus(), j.getClosesAt(), j.getCreatedAt(), r.getCompanyName(), r.getCompanyWebsite(),
                r.getVerificationStatus() == VerificationStatus.APPROVED,
                privateView ? j.getAdminRemarks() : null, privateView ? applicants : null);
    }

    public ApplicationResponse application(JobApplication a) {
        CandidateProfile c = a.getCandidate();
        Job j = a.getJob();
        return new ApplicationResponse(a.getId(), j.getId(), j.getTitle(), j.getRecruiter().getCompanyName(), a.getStatus(),
                a.getCoverNote(), a.getInterviewAt(), a.getInterviewNotes(), a.getAppliedAt(),
                c.getUser().getFullName(), c.getUser().getEmail(), c.getPhone(), c.getLocation(), c.getSkills(),
                c.getEducation(), c.getExperienceYears(), c.getResumeFile() != null);
    }

    public VerificationReportResponse report(VerificationReport r) {
        List<IndicatorDto> indicators = List.of();
        try {
            if (r.getIndicatorsJson() != null) {
                indicators = json.readValue(r.getIndicatorsJson(), new TypeReference<List<IndicatorDto>>() {});
            }
        } catch (JsonProcessingException e) {
            // leave empty: a corrupted indicator blob must not break the whole screen
        }
        List<String> recs = r.getRecommendations() == null || r.getRecommendations().isBlank()
                ? List.of() : Arrays.asList(r.getRecommendations().split("\n"));
        return new VerificationReportResponse(r.getId(), r.getRiskScore(), r.getRiskLevel(), r.getVerificationStatus(),
                indicators, r.getExplanation(), recs, RiskCalculator.DISCLAIMER, r.getCreatedAt());
    }

    public ExternalJobResponse externalJob(ExternalJob e, VerificationReport latest, List<VerificationReport> all) {
        return new ExternalJobResponse(e.getId(), e.getJobUrl(), e.getCompanyName(), e.getJobTitle(), e.getLocation(),
                e.getSalary(), e.getRecruiterEmail(), e.getJobSource(), e.getDescription(), e.isFeeRequested(),
                e.getFeeDetails(), e.getSubmittedAt(), latest == null ? null : report(latest),
                all == null ? null : all.stream().map(this::report).toList());
    }

    public JobReportResponse jobReport(JobReport r, VerificationReport latest) {
        ExternalJob e = r.getExternalJob();
        return new JobReportResponse(r.getId(), e.getId(), e.getJobTitle(), e.getCompanyName(), e.getJobUrl(),
                r.getReportedBy().getFullName(), r.getReportedBy().getEmail(), r.getReason(), r.getStatus(),
                r.getAdminNotes(), r.getCreatedAt(),
                latest == null ? null : latest.getRiskLevel(), latest == null ? null : latest.getRiskScore());
    }

    public AuditLogResponse audit(AuditLog a) {
        return new AuditLogResponse(a.getId(), a.getUser() == null ? null : a.getUser().getEmail(), a.getAction(),
                a.getEntityType(), a.getEntityId(), a.getDetails(), a.getIpAddress(), a.getCreatedAt());
    }
}
