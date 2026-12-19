package com.jobguard.controller;

import com.jobguard.dto.request.Requests.ReportJobRequest;
import com.jobguard.dto.response.Responses.MessageResponse;
import com.jobguard.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidate")
public class ReportController {
    private final CandidateService service;

    public ReportController(CandidateService service) { this.service = service; }

    @PostMapping("/report-job")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse report(@Valid @RequestBody ReportJobRequest r) { return service.reportJob(r); }
}
