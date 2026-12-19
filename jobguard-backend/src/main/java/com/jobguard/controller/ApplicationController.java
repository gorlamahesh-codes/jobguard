package com.jobguard.controller;

import com.jobguard.dto.request.Requests.ApplyRequest;
import com.jobguard.dto.response.Responses.ApplicationResponse;
import com.jobguard.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApplicationController {
    private final ApplicationService service;

    public ApplicationController(ApplicationService service) { this.service = service; }

    @PostMapping("/applications/{jobId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@PathVariable Long jobId, @Valid @RequestBody(required = false) ApplyRequest r) {
        return service.apply(jobId, r);
    }

    @GetMapping("/candidate/applications")
    public List<ApplicationResponse> mine() { return service.mine(); }
}
