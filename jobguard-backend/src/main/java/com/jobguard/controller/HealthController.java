package com.jobguard.controller;

import com.jobguard.dto.response.Responses.PublicStats;
import com.jobguard.enums.JobStatus;
import com.jobguard.enums.ReportStatus;
import com.jobguard.enums.VerificationStatus;
import com.jobguard.repository.JobReportRepository;
import com.jobguard.repository.JobRepository;
import com.jobguard.repository.RecruiterProfileRepository;
import com.jobguard.repository.VerificationReportRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {
    private final VerificationReportRepository reports;
    private final RecruiterProfileRepository recruiters;
    private final JobRepository jobs;
    private final JobReportRepository jobReports;

    public HealthController(VerificationReportRepository reports, RecruiterProfileRepository recruiters,
                            JobRepository jobs, JobReportRepository jobReports) {
        this.reports = reports; this.recruiters = recruiters; this.jobs = jobs; this.jobReports = jobReports;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "application", "JobGuard", "time", LocalDateTime.now().toString());
    }

    /** Aggregate numbers for the public home page (no personal data). */
    @GetMapping("/public/stats")
    public PublicStats stats() {
        return new PublicStats(reports.count(), recruiters.countByVerificationStatus(VerificationStatus.APPROVED),
                jobs.countByStatus(JobStatus.ACTIVE), jobReports.count());
    }
}
