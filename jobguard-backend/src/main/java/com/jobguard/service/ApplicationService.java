package com.jobguard.service;

import com.jobguard.dto.request.Requests.ApplyRequest;
import com.jobguard.dto.response.Responses.ApplicationResponse;
import com.jobguard.entity.CandidateProfile;
import com.jobguard.entity.Job;
import com.jobguard.entity.JobApplication;
import com.jobguard.enums.JobStatus;
import com.jobguard.exception.BadRequestException;
import com.jobguard.exception.ConflictException;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.JobApplicationRepository;
import com.jobguard.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ApplicationService {
    private final JobRepository jobs;
    private final JobApplicationRepository applications;
    private final CandidateService candidateService;
    private final NotificationService notifications;
    private final AuditService audit;
    private final Mapper mapper;

    public ApplicationService(JobRepository jobs, JobApplicationRepository applications, CandidateService candidateService,
                              NotificationService notifications, AuditService audit, Mapper mapper) {
        this.jobs = jobs; this.applications = applications; this.candidateService = candidateService;
        this.notifications = notifications; this.audit = audit; this.mapper = mapper;
    }

    public ApplicationResponse apply(Long jobId, ApplyRequest r) {
        CandidateProfile c = candidateService.myProfile();
        Job job = jobs.findById(jobId).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (job.getStatus() != JobStatus.ACTIVE || !job.getRecruiter().getUser().isEnabled()
                || (job.getClosesAt() != null && job.getClosesAt().isBefore(LocalDate.now()))) {
            throw new BadRequestException("This job is no longer accepting applications.");
        }
        if (applications.existsByCandidateIdAndJobId(c.getId(), jobId)) {
            throw new ConflictException("You have already applied for this job.");
        }
        JobApplication a = new JobApplication();
        a.setCandidate(c);
        a.setJob(job);
        a.setCoverNote(r == null || r.coverNote() == null || r.coverNote().isBlank() ? null : r.coverNote().trim());
        applications.save(a);
        notifications.notify(job.getRecruiter().getUser(),
                c.getUser().getFullName() + " applied for \"" + job.getTitle() + "\".");
        audit.log(c.getUser(), "JOB_APPLIED", "JobApplication", a.getId(), "Job " + job.getId());
        return mapper.application(a);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> mine() {
        CandidateProfile c = candidateService.myProfile();
        return applications.findByCandidateIdOrderByAppliedAtDesc(c.getId()).stream().map(mapper::application).toList();
    }
}
