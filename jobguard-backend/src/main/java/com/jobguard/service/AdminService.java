package com.jobguard.service;

import com.jobguard.dto.request.Requests.DecisionRequest;
import com.jobguard.dto.request.Requests.ReportUpdate;
import com.jobguard.dto.response.Responses.*;
import com.jobguard.entity.*;
import com.jobguard.enums.*;
import com.jobguard.exception.BadRequestException;
import com.jobguard.exception.ForbiddenException;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminService {
    private final CurrentUser current;
    private final UserRepository users;
    private final RecruiterProfileRepository recruiters;
    private final JobRepository jobs;
    private final JobApplicationRepository applications;
    private final VerificationReportRepository reports;
    private final ExternalJobRepository externalJobs;
    private final JobReportRepository jobReports;
    private final AuditLogRepository auditLogs;
    private final FileStorageService files;
    private final NotificationService notifications;
    private final AuditService audit;
    private final Mapper mapper;

    public AdminService(CurrentUser current, UserRepository users, RecruiterProfileRepository recruiters, JobRepository jobs,
                        JobApplicationRepository applications, VerificationReportRepository reports,
                        ExternalJobRepository externalJobs, JobReportRepository jobReports, AuditLogRepository auditLogs,
                        FileStorageService files, NotificationService notifications, AuditService audit, Mapper mapper) {
        this.current = current; this.users = users; this.recruiters = recruiters; this.jobs = jobs;
        this.applications = applications; this.reports = reports; this.externalJobs = externalJobs;
        this.jobReports = jobReports; this.auditLogs = auditLogs; this.files = files; this.notifications = notifications;
        this.audit = audit; this.mapper = mapper;
    }

    // ---------- dashboard & analytics ----------
    @Transactional(readOnly = true)
    public AdminDashboard dashboard() {
        return new AdminDashboard(users.count(), users.countByRole(Role.CANDIDATE), users.countByRole(Role.RECRUITER),
                recruiters.countByVerificationStatus(VerificationStatus.APPROVED),
                recruiters.countByVerificationStatus(VerificationStatus.PENDING), jobs.count(),
                jobs.countByStatus(JobStatus.PENDING_APPROVAL), reports.count(), reports.countByRiskLevel(RiskLevel.HIGH),
                jobReports.countByStatus(ReportStatus.OPEN),
                auditLogs.findTop10ByOrderByCreatedAtDesc().stream().map(mapper::audit).toList());
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse analytics() {
        Map<String, Long> risk = new LinkedHashMap<>();
        for (RiskLevel l : RiskLevel.values()) risk.put(l.name(), reports.countByRiskLevel(l));
        Map<String, Long> apps = zero(ApplicationStatus.values());
        for (Object[] row : applications.countByStatusGrouped()) apps.put(row[0].toString(), (Long) row[1]);
        Map<String, Long> jobStatus = new LinkedHashMap<>();
        for (JobStatus s : JobStatus.values()) jobStatus.put(s.name(), jobs.countByStatus(s));
        Map<String, Long> rec = new LinkedHashMap<>();
        for (VerificationStatus s : VerificationStatus.values()) rec.put(s.name(), recruiters.countByVerificationStatus(s));
        Map<String, Long> src = zero(JobSource.values());
        for (Object[] row : externalJobs.countBySource()) src.put(row[0].toString(), (Long) row[1]);
        Map<String, Long> rep = new LinkedHashMap<>();
        for (ReportStatus s : ReportStatus.values()) rep.put(s.name(), jobReports.countByStatus(s));
        return new AnalyticsResponse(risk, apps, jobStatus, rec, src, rep);
    }

    private static Map<String, Long> zero(Enum<?>[] values) {
        Map<String, Long> m = new LinkedHashMap<>();
        for (Enum<?> e : values) m.put(e.name(), 0L);
        return m;
    }

    // ---------- users ----------
    @Transactional(readOnly = true)
    public List<UserResponse> users(Role role) {
        List<User> list = role == null ? users.findAllByOrderByCreatedAtDesc() : users.findByRoleOrderByCreatedAtDesc(role);
        return list.stream().map(mapper::user).toList();
    }

    public UserResponse setEnabled(Long id, boolean enabled) {
        User admin = current.get();
        User u = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (u.getRole() == Role.ADMIN) throw new ForbiddenException("Administrator accounts cannot be suspended here.");
        u.setEnabled(enabled);
        audit.log(admin, enabled ? "USER_ACTIVATED" : "USER_SUSPENDED", "User", u.getId(), u.getEmail());
        return mapper.user(u);
    }

    // ---------- recruiters ----------
    @Transactional(readOnly = true)
    public List<CompanyResponse> recruiters(VerificationStatus status) {
        List<RecruiterProfile> list = status == null ? recruiters.findAllByOrderByCreatedAtDesc()
                : recruiters.findByVerificationStatusOrderByCreatedAtDesc(status);
        return list.stream().map(mapper::company).toList();
    }

    @Transactional(readOnly = true)
    public CompanyResponse recruiter(Long id) { return mapper.company(recruiterById(id)); }

    public CompanyResponse approveRecruiter(Long id, DecisionRequest r) {
        RecruiterProfile p = recruiterById(id);
        p.setVerificationStatus(VerificationStatus.APPROVED);
        p.setAdminRemarks(r == null ? null : blank(r.remarks()));
        p.setVerifiedAt(LocalDateTime.now());
        notifications.notify(p.getUser(), "Your company \"" + p.getCompanyName() + "\" has been approved. You can now post jobs.");
        audit.log(current.get(), "RECRUITER_APPROVED", "RecruiterProfile", p.getId(), p.getCompanyName());
        return mapper.company(p);
    }

    public CompanyResponse rejectRecruiter(Long id, DecisionRequest r) {
        if (r == null || blank(r.remarks()) == null) throw new BadRequestException("Please give a reason (remarks) when rejecting a recruiter.");
        RecruiterProfile p = recruiterById(id);
        p.setVerificationStatus(VerificationStatus.REJECTED);
        p.setAdminRemarks(r.remarks().trim());
        p.setVerifiedAt(null);
        for (Job j : jobs.findByRecruiterIdAndStatus(p.getId(), JobStatus.ACTIVE)) j.setStatus(JobStatus.CLOSED);
        notifications.notify(p.getUser(), "Your company verification was rejected: " + r.remarks().trim());
        audit.log(current.get(), "RECRUITER_REJECTED", "RecruiterProfile", p.getId(), r.remarks().trim());
        return mapper.company(p);
    }

    public FileDownload recruiterDocument(Long recruiterId, String storedName) {
        RecruiterProfile p = recruiterById(recruiterId);
        return mapper.documents(p).stream().filter(d -> d.storedName().equals(storedName)).findFirst()
                .map(d -> new FileDownload(files.load(d.storedName()), d.originalName()))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    // ---------- jobs ----------
    @Transactional(readOnly = true)
    public List<JobResponse> jobs(JobStatus status) {
        List<Job> list = status == null ? jobs.findAllByOrderByCreatedAtDesc() : jobs.findByStatusOrderByCreatedAtDesc(status);
        return list.stream().map(j -> mapper.job(j, true, applications.countByJobId(j.getId()))).toList();
    }

    public JobResponse approveJob(Long id) {
        Job j = jobById(id);
        if (j.getStatus() != JobStatus.PENDING_APPROVAL) throw new BadRequestException("Only jobs pending approval can be approved.");
        if (j.getRecruiter().getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new BadRequestException("The recruiter's company is not approved, so this job cannot be activated.");
        }
        j.setStatus(JobStatus.ACTIVE);
        j.setAdminRemarks(null);
        notifications.notify(j.getRecruiter().getUser(), "Your job \"" + j.getTitle() + "\" was approved and is now live.");
        audit.log(current.get(), "JOB_APPROVED", "Job", j.getId(), j.getTitle());
        return mapper.job(j, true, applications.countByJobId(id));
    }

    public JobResponse rejectJob(Long id, DecisionRequest r) {
        if (r == null || blank(r.remarks()) == null) throw new BadRequestException("Please give a reason (remarks) when rejecting a job.");
        Job j = jobById(id);
        if (j.getStatus() != JobStatus.PENDING_APPROVAL) throw new BadRequestException("Only jobs pending approval can be rejected.");
        j.setStatus(JobStatus.REJECTED);
        j.setAdminRemarks(r.remarks().trim());
        notifications.notify(j.getRecruiter().getUser(), "Your job \"" + j.getTitle() + "\" was rejected: " + r.remarks().trim());
        audit.log(current.get(), "JOB_REJECTED", "Job", j.getId(), r.remarks().trim());
        return mapper.job(j, true, applications.countByJobId(id));
    }

    // ---------- verification reports and complaints ----------
    @Transactional(readOnly = true)
    public List<VerificationRow> verifications() {
        return reports.findTop200ByOrderByCreatedAtDesc().stream().map(r -> {
            ExternalJob e = r.getExternalJob();
            return new VerificationRow(r.getId(), e.getId(), e.getUser().getEmail(), e.getCompanyName(), e.getJobTitle(),
                    e.getJobSource(), r.getRiskScore(), r.getRiskLevel(), r.getCreatedAt());
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<JobReportResponse> jobReports(ReportStatus status) {
        List<JobReport> list = status == null ? jobReports.findAllByOrderByCreatedAtDesc()
                : jobReports.findByStatusOrderByCreatedAtDesc(status);
        return list.stream().map(r -> mapper.jobReport(r,
                reports.findFirstByExternalJobIdOrderByCreatedAtDesc(r.getExternalJob().getId()).orElse(null))).toList();
    }

    @Transactional(readOnly = true)
    public JobReportResponse jobReport(Long id) {
        JobReport r = jobReportById(id);
        return mapper.jobReport(r, reports.findFirstByExternalJobIdOrderByCreatedAtDesc(r.getExternalJob().getId()).orElse(null));
    }

    @Transactional(readOnly = true)
    public ExternalJobResponse jobReportVerification(Long id) {
        ExternalJob e = jobReportById(id).getExternalJob();
        List<VerificationReport> all = reports.findByExternalJobIdOrderByCreatedAtDesc(e.getId());
        return mapper.externalJob(e, all.isEmpty() ? null : all.get(0), all);
    }

    public JobReportResponse updateJobReport(Long id, ReportUpdate r) {
        JobReport jr = jobReportById(id);
        jr.setStatus(r.status());
        jr.setAdminNotes(blank(r.adminNotes()));
        audit.log(current.get(), "REPORT_UPDATED", "JobReport", jr.getId(), r.status().name());
        return mapper.jobReport(jr, reports.findFirstByExternalJobIdOrderByCreatedAtDesc(jr.getExternalJob().getId()).orElse(null));
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> auditLogs() {
        return auditLogs.findTop200ByOrderByCreatedAtDesc().stream().map(mapper::audit).toList();
    }

    // ---------- helpers ----------
    private RecruiterProfile recruiterById(Long id) {
        return recruiters.findById(id).orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));
    }
    private Job jobById(Long id) { return jobs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job not found")); }
    private JobReport jobReportById(Long id) {
        return jobReports.findById(id).orElseThrow(() -> new ResourceNotFoundException("Report not found"));
    }
    private static String blank(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
