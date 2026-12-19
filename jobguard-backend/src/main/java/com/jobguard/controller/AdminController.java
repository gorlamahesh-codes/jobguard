package com.jobguard.controller;

import com.jobguard.dto.request.Requests.DecisionRequest;
import com.jobguard.dto.request.Requests.ReportUpdate;
import com.jobguard.dto.response.Responses.*;
import com.jobguard.enums.JobStatus;
import com.jobguard.enums.ReportStatus;
import com.jobguard.enums.Role;
import com.jobguard.enums.VerificationStatus;
import com.jobguard.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) { this.service = service; }

    @GetMapping("/dashboard")
    public AdminDashboard dashboard() { return service.dashboard(); }

    @GetMapping("/analytics")
    public AnalyticsResponse analytics() { return service.analytics(); }

    // users
    @GetMapping("/users")
    public List<UserResponse> users(@RequestParam(required = false) Role role) { return service.users(role); }

    @PutMapping("/users/{id}/suspend")
    public UserResponse suspend(@PathVariable Long id) { return service.setEnabled(id, false); }

    @PutMapping("/users/{id}/activate")
    public UserResponse activate(@PathVariable Long id) { return service.setEnabled(id, true); }

    // recruiters
    @GetMapping("/recruiters")
    public List<CompanyResponse> recruiters(@RequestParam(required = false) VerificationStatus status) { return service.recruiters(status); }

    @GetMapping("/recruiters/pending")
    public List<CompanyResponse> pending() { return service.recruiters(VerificationStatus.PENDING); }

    @GetMapping("/recruiters/{id}")
    public CompanyResponse recruiter(@PathVariable Long id) { return service.recruiter(id); }

    @PutMapping("/recruiters/{id}/approve")
    public CompanyResponse approve(@PathVariable Long id, @Valid @RequestBody(required = false) DecisionRequest r) {
        return service.approveRecruiter(id, r);
    }

    @PutMapping("/recruiters/{id}/reject")
    public CompanyResponse reject(@PathVariable Long id, @Valid @RequestBody DecisionRequest r) { return service.rejectRecruiter(id, r); }

    @GetMapping("/recruiters/{id}/documents/{storedName}")
    public ResponseEntity<Resource> document(@PathVariable Long id, @PathVariable String storedName) {
        return CandidateController.toResponse(service.recruiterDocument(id, storedName));
    }

    // jobs
    @GetMapping("/jobs")
    public List<JobResponse> jobs(@RequestParam(required = false) JobStatus status) { return service.jobs(status); }

    @PutMapping("/jobs/{id}/approve")
    public JobResponse approveJob(@PathVariable Long id) { return service.approveJob(id); }

    @PutMapping("/jobs/{id}/reject")
    public JobResponse rejectJob(@PathVariable Long id, @Valid @RequestBody DecisionRequest r) { return service.rejectJob(id, r); }

    // verification reports and complaints
    @GetMapping("/verifications")
    public List<VerificationRow> verifications() { return service.verifications(); }

    @GetMapping("/reports")
    public List<JobReportResponse> reports(@RequestParam(required = false) ReportStatus status) { return service.jobReports(status); }

    @GetMapping("/reports/{id}")
    public JobReportResponse report(@PathVariable Long id) { return service.jobReport(id); }

    @GetMapping("/reports/{id}/verification")
    public ExternalJobResponse reportVerification(@PathVariable Long id) { return service.jobReportVerification(id); }

    @PutMapping("/reports/{id}")
    public JobReportResponse updateReport(@PathVariable Long id, @Valid @RequestBody ReportUpdate r) { return service.updateJobReport(id, r); }

    @GetMapping("/audit-logs")
    public List<AuditLogResponse> auditLogs() { return service.auditLogs(); }
}
