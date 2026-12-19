package com.jobguard.service;

import com.jobguard.dto.request.Requests.CandidateProfileUpdate;
import com.jobguard.dto.request.Requests.ReportJobRequest;
import com.jobguard.dto.response.Responses.*;
import com.jobguard.entity.*;
import com.jobguard.enums.RiskLevel;
import com.jobguard.exception.BadRequestException;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class CandidateService {
    private final CurrentUser current;
    private final CandidateProfileRepository profiles;
    private final ExternalJobRepository externalJobs;
    private final VerificationReportRepository reports;
    private final JobRepository jobs;
    private final JobApplicationRepository applications;
    private final JobReportRepository jobReports;
    private final FileStorageService files;
    private final AuditService audit;
    private final Mapper mapper;

    public CandidateService(CurrentUser current, CandidateProfileRepository profiles, ExternalJobRepository externalJobs,
                            VerificationReportRepository reports, JobRepository jobs, JobApplicationRepository applications,
                            JobReportRepository jobReports, FileStorageService files, AuditService audit, Mapper mapper) {
        this.current = current; this.profiles = profiles; this.externalJobs = externalJobs; this.reports = reports;
        this.jobs = jobs; this.applications = applications; this.jobReports = jobReports; this.files = files;
        this.audit = audit; this.mapper = mapper;
    }

    public CandidateProfile myProfile() {
        User u = current.get();
        return profiles.findByUserId(u.getId()).orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    public CandidateProfileResponse getProfile() { return mapper.candidate(myProfile()); }

    public CandidateProfileResponse updateProfile(CandidateProfileUpdate r) {
        CandidateProfile p = myProfile();
        p.getUser().setFullName(r.fullName().trim());
        p.getUser().setUpdatedAt(LocalDateTime.now());
        p.setPhone(blank(r.phone()));
        p.setLocation(blank(r.location()));
        p.setSkills(blank(r.skills()));
        p.setEducation(blank(r.education()));
        p.setExperienceYears(r.experienceYears());
        audit.log(p.getUser(), "PROFILE_UPDATED", "CandidateProfile", p.getId(), null);
        return mapper.candidate(p);
    }

    public CandidateProfileResponse uploadResume(MultipartFile file) {
        CandidateProfile p = myProfile();
        String stored = files.store(file, FileStorageService.RESUME_TYPES);
        files.deleteQuietly(p.getResumeFile());
        p.setResumeFile(stored);
        String original = file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename();
        p.setResumeOriginalName(original.length() > 200 ? original.substring(0, 200) : original);
        audit.log(p.getUser(), "RESUME_UPLOADED", "CandidateProfile", p.getId(), null);
        return mapper.candidate(p);
    }

    public FileDownload resume() {
        CandidateProfile p = myProfile();
        if (p.getResumeFile() == null) throw new ResourceNotFoundException("No resume uploaded yet.");
        return new FileDownload(files.load(p.getResumeFile()), p.getResumeOriginalName());
    }

    public CandidateDashboard dashboard() {
        User u = current.get();
        CandidateProfile p = myProfile();

        // latest report per external job, newest first
        Map<Long, VerificationReport> latest = new LinkedHashMap<>();
        for (VerificationReport r : reports.findByExternalJobUserIdOrderByCreatedAtDesc(u.getId())) {
            latest.putIfAbsent(r.getExternalJob().getId(), r);
        }
        long low = latest.values().stream().filter(r -> r.getRiskLevel() == RiskLevel.LOW).count();
        long med = latest.values().stream().filter(r -> r.getRiskLevel() == RiskLevel.MEDIUM).count();
        long high = latest.values().stream().filter(r -> r.getRiskLevel() == RiskLevel.HIGH).count();

        List<ExternalJobResponse> recent = externalJobs.findByUserIdOrderBySubmittedAtDesc(u.getId()).stream().limit(5)
                .map(e -> mapper.externalJob(e, latest.get(e.getId()), null)).toList();

        List<Job> active = jobs.searchActive("", "", LocalDate.now());
        List<String> skills = new ArrayList<>();
        if (p.getSkills() != null) {
            for (String s : p.getSkills().split("[,;]")) if (s.trim().length() > 1) skills.add(s.trim().toLowerCase());
        }
        List<Job> matched = active.stream().filter(j -> {
            String hay = (j.getTitle() + " " + j.getDescription()).toLowerCase();
            return skills.stream().anyMatch(hay::contains);
        }).limit(5).toList();
        List<Job> recommended = matched.isEmpty() ? active.stream().limit(5).toList() : matched;

        List<ApplicationResponse> recentApps = applications.findByCandidateIdOrderByAppliedAtDesc(p.getId()).stream()
                .limit(5).map(mapper::application).toList();

        return new CandidateDashboard(latest.size(), low, med, high, recent,
                recommended.stream().map(j -> mapper.job(j, false, null)).toList(), recentApps);
    }

    public MessageResponse reportJob(ReportJobRequest r) {
        User u = current.get();
        ExternalJob e = externalJobs.findByIdAndUserId(r.externalJobId(), u.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Verification record not found."));
        JobReport jr = new JobReport();
        jr.setExternalJob(e);
        jr.setReportedBy(u);
        jr.setReason(r.reason().trim());
        jobReports.save(jr);
        audit.log(u, "JOB_REPORTED", "JobReport", jr.getId(), e.getCompanyName() + " - " + e.getJobTitle());
        return new MessageResponse("Thank you. Your report was sent to the JobGuard administrators for review.");
    }

    private static String blank(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
