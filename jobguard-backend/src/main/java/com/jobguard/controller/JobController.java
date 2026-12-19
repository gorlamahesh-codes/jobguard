package com.jobguard.controller;

import com.jobguard.dto.response.Responses.JobResponse;
import com.jobguard.service.JobService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Public job board (GET only; see SecurityConfig). */
@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService service;

    public JobController(JobService service) { this.service = service; }

    @GetMapping
    public List<JobResponse> search(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) String location) {
        return service.search(q, location);
    }

    @GetMapping("/{id}")
    public JobResponse get(@PathVariable Long id) { return service.get(id); }
}
