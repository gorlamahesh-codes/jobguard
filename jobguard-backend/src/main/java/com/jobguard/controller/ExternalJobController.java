package com.jobguard.controller;

import com.jobguard.dto.request.Requests.VerifyJobRequest;
import com.jobguard.dto.response.Responses.ExternalJobResponse;
import com.jobguard.service.JobVerificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** External job verification (the JobGuard core feature). All endpoints are candidate-only via SecurityConfig. */
@RestController
@RequestMapping("/api/candidate")
public class ExternalJobController {
    private final JobVerificationService service;

    public ExternalJobController(JobVerificationService service) { this.service = service; }

    @PostMapping("/verify-job")
    @ResponseStatus(HttpStatus.CREATED)
    public ExternalJobResponse verify(@Valid @RequestBody VerifyJobRequest r) { return service.verify(r); }

    @GetMapping("/verification-history")
    public List<ExternalJobResponse> history() { return service.history(); }

    @GetMapping("/verification-history/{id}")
    public ExternalJobResponse get(@PathVariable Long id) { return service.get(id); }

    @PostMapping("/verification-history/{id}/recheck")
    public ExternalJobResponse recheck(@PathVariable Long id) { return service.recheck(id); }
}
