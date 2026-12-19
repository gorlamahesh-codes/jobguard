package com.jobguard.service;

import com.jobguard.dto.response.Responses.JobResponse;
import com.jobguard.entity.Job;
import com.jobguard.enums.JobStatus;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Public job board: only ACTIVE, not-expired jobs from enabled recruiters are visible. */
@Service
@Transactional(readOnly = true)
public class JobService {
    private final JobRepository jobs;
    private final Mapper mapper;

    public JobService(JobRepository jobs, Mapper mapper) { this.jobs = jobs; this.mapper = mapper; }

    public List<JobResponse> search(String q, String location) {
        return jobs.searchActive(q == null ? "" : q.trim(), location == null ? "" : location.trim(), LocalDate.now())
                .stream().map(j -> mapper.job(j, false, null)).toList();
    }

    public JobResponse get(Long id) {
        Job j = jobs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        boolean visible = j.getStatus() == JobStatus.ACTIVE && j.getRecruiter().getUser().isEnabled()
                && (j.getClosesAt() == null || !j.getClosesAt().isBefore(LocalDate.now()));
        if (!visible) throw new ResourceNotFoundException("Job not found or no longer available");
        return mapper.job(j, false, null);
    }
}
