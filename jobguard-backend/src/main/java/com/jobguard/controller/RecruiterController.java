package com.jobguard.controller;

import com.jobguard.dto.request.Requests.*;
import com.jobguard.dto.response.Responses.*;
import com.jobguard.service.RecruiterService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
public class RecruiterController {
    private final RecruiterService service;

    public RecruiterController(RecruiterService service) { this.service = service; }

    @GetMapping("/dashboard")
    public RecruiterDashboard dashboard() { return service.dashboard(); }

    // company
    @GetMapping("/company")
    public CompanyResponse company() { return service.company(); }

    @PutMapping("/company")
    public CompanyResponse updateCompany(@Valid @RequestBody CompanyUpdate r) { return service.updateCompany(r); }

    @PostMapping(value = "/company/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CompanyResponse upload(@RequestParam("file") MultipartFile file) { return service.uploadDocument(file); }

    @DeleteMapping("/company/documents/{storedName}")
    public CompanyResponse deleteDocument(@PathVariable String storedName) { return service.deleteDocument(storedName); }

    // jobs
    @GetMapping("/jobs")
    public List<JobResponse> jobs() { return service.myJobs(); }

    @GetMapping("/jobs/{id}")
    public JobResponse job(@PathVariable Long id) { return service.myJob(id); }

    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest r) { return service.createJob(r); }

    @PutMapping("/jobs/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest r) { return service.updateJob(id, r); }

    @PutMapping("/jobs/{id}/close")
    public JobResponse close(@PathVariable Long id) { return service.closeJob(id); }

    @DeleteMapping("/jobs/{id}")
    public MessageResponse delete(@PathVariable Long id) { return service.deleteJob(id); }

    // applications
    @GetMapping("/applications")
    public List<ApplicationResponse> applications(@RequestParam(required = false) Long jobId) { return service.applications(jobId); }

    @GetMapping("/applications/{id}")
    public ApplicationResponse application(@PathVariable Long id) { return service.application(id); }

    @PutMapping("/applications/{id}/status")
    public ApplicationResponse status(@PathVariable Long id, @Valid @RequestBody StatusUpdate r) { return service.updateStatus(id, r); }

    @PutMapping("/applications/{id}/interview")
    public ApplicationResponse interview(@PathVariable Long id, @Valid @RequestBody InterviewRequest r) { return service.scheduleInterview(id, r); }

    @GetMapping("/applications/{id}/resume")
    public ResponseEntity<Resource> resume(@PathVariable Long id) {
        return CandidateController.toResponse(service.candidateResume(id));
    }
}
