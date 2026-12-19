package com.jobguard.service;

import com.jobguard.dto.request.Requests.*;
import com.jobguard.dto.response.Responses.*;
import com.jobguard.entity.*;
import com.jobguard.enums.*;
import com.jobguard.exception.BadRequestException;
import com.jobguard.exception.ForbiddenException;
import com.jobguard.exception.ResourceNotFoundException;
import com.jobguard.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class RecruiterService {
    private final CurrentUser current;
    private final RecruiterProfileRepository profiles;
    private final JobRepository jobs;
    private final JobApplicationRepository applications;
    private final FileStorageService files;
    private final NotificationService notifications;
    private final AuditService audit;
    private final Mapper mapper;

    public RecruiterService(CurrentUser current, RecruiterProfileRepository profiles, JobRepository jobs,
                            JobApplicationRepository applications, FileStorageService files,
                            NotificationService notifications, AuditService audit, Mapper mapper) {
        this.current = current; this.profiles = profiles; this.jobs = jobs; this.applications = applications;
        this.files = files; this.notifications = notifications; this.audit = audit; this.mapper = mapper;
    }

    private RecruiterProfile me() {
        User u = current.get();
        return profiles.findByUserId(u.getId()).orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }

    // ---------- company ----------
    public CompanyResponse company() { return mapper.company(me()); }

    public CompanyResponse updateCompany(CompanyUpdate r) {
        RecruiterProfile p = me();
        String newEmail = blank(r.officialEmail()) == null ? null : r.officialEmail().trim().toLowerCase();
        boolean identityChanged = !p.getCompanyName().equalsIgnoreCase(r.companyName().trim())
                || !Objects.equals(p.getOfficialEmail(), newEmail);
        p.setCompanyName(r.companyName().trim());
        p.setCompanyWebsite(blank(r.companyWebsite()));
        p.setOfficialEmail(newEmail);
        p.setRegistrationNumber(blank(r.registrationNumber()));
        p.setAbout(blank(r.about()));
        if (identityChanged && p.getVerificationStatus() != VerificationStatus.PENDING) {
            // Changing company identity after approval/rejection requires a fresh admin review.
            p.setVerificationStatus(VerificationStatus.PENDING);
            p.setAdminRemarks("Company details changed; re-verification required.");
            p.setVerifiedAt(null);
            for (Job j : jobs.findByRecruiterIdAndStatus(p.getId(), JobStatus.ACTIVE)) j.setStatus(JobStatus.PENDING_APPROVAL);
        }
        audit.log(p.getUser(), "COMPANY_UPDATED", "RecruiterProfile", p.getId(), null);
        return mapper.company(p);
    }

    public CompanyResponse uploadDocument(MultipartFile file) {
        RecruiterProfile p = me();
        List<DocumentInfo> docs = mapper.documents(p);
        if (docs.size() >= 5) throw new BadRequestException("You can upload at most 5 documents. Delete one first.");
        String stored = files.store(file, FileStorageService.DOCUMENT_TYPES);
        String original = file.getOriginalFilename() == null ? "document" : file.getOriginalFilename().replace("|", "_").replace("\n", " ");
        String line = stored + "|" + (original.length() > 150 ? original.substring(0, 150) : original);
        p.setDocumentPaths(p.getDocumentPaths() == null || p.getDocumentPaths().isBlank() ? line : p.getDocumentPaths() + "\n" + line);
        if (p.getVerificationStatus() == VerificationStatus.REJECTED) {
            p.setVerificationStatus(VerificationStatus.PENDING);
            p.setAdminRemarks(null);
        }
        audit.log(p.getUser(), "COMPANY_DOCUMENT_UPLOADED", "RecruiterProfile", p.getId(), null);
        return mapper.company(p);
    }

    public CompanyResponse deleteDocument(String storedName) {
        RecruiterProfile p = me();
        List<String> keep = new ArrayList<>();
        boolean found = false;
        for (DocumentInfo d : mapper.documents(p)) {
            if (d.storedName().equals(storedName)) { found = true; files.deleteQuietly(storedName); }
            else keep.add(d.storedName() + "|" + d.originalName());
        }
        if (!found) throw new ResourceNotFoundException("Document not found");
        p.setDocumentPaths(String.join("\n", keep));
        return mapper.company(p);
    }

    // ---------- dashboard ----------
    @Transactional(readOnly = true)
    public RecruiterDashboard dashboard() {
        RecruiterProfile p = me();
        Long id = p.getId();
        List<ApplicationResponse> recent = applications.findByJobRecruiterIdOrderByAppliedAtDesc(id).stream()
                .limit(5).map(mapper::application).toList();
        return new RecruiterDashboard(jobs.countByRecruiterId(id), jobs.countByRecruiterIdAndStatus(id, JobStatus.ACTIVE),
                jobs.countByRecruiterIdAndStatus(id, JobStatus.PENDING_APPROVAL), applications.countByJobRecruiterId(id),
                applications.countByJobRecruiterIdAndStatus(id, ApplicationStatus.SHORTLISTED),
                p.getVerificationStatus(), p.getCompanyName(), recent);
    }

    // ---------- jobs ----------
    public JobResponse createJob(JobRequest r) {
        RecruiterProfile p = me();
        if (p.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new ForbiddenException("Your company must be approved by an administrator before you can post jobs.");
        }
        Job j = new Job();
        j.setRecruiter(p);
        apply(j, r);
        j.setStatus(JobStatus.PENDING_APPROVAL);
        jobs.save(j);
        audit.log(p.getUser(), "JOB_CREATED", "Job", j.getId(), j.getTitle());
        return mapper.job(j, true, 0L);
    }

    public JobResponse updateJob(Long id, JobRequest r) {
        Job j = ownedJob(id);
        if (j.getStatus() == JobStatus.CLOSED) throw new BadRequestException("A closed job cannot be edited.");
        if (j.getRecruiter().getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new ForbiddenException("Your company is not currently approved.");
        }
        apply(j, r);
        j.setStatus(JobStatus.PENDING_APPROVAL); // any edit must be re-approved
        j.setAdminRemarks(null);
        j.setUpdatedAt(LocalDateTime.now());
        audit.log(j.getRecruiter().getUser(), "JOB_UPDATED", "Job", j.getId(), j.getTitle());
        return mapper.job(j, true, applications.countByJobId(j.getId()));
    }

    public JobResponse closeJob(Long id) {
        Job j = ownedJob(id);
        j.setStatus(JobStatus.CLOSED);
        j.setUpdatedAt(LocalDateTime.now());
        audit.log(j.getRecruiter().getUser(), "JOB_CLOSED", "Job", j.getId(), j.getTitle());
        return mapper.job(j, true, applications.countByJobId(j.getId()));
    }

    public MessageResponse deleteJob(Long id) {
        Job j = ownedJob(id);
        if (applications.countByJobId(id) > 0) {
            throw new BadRequestException("This job already has applications. Close it instead of deleting it.");
        }
        jobs.delete(j);
        audit.log(j.getRecruiter().getUser(), "JOB_DELETED", "Job", id, j.getTitle());
        return new MessageResponse("Job deleted.");
    }

    @Transactional(readOnly = true)
    public List<JobResponse> myJobs() {
        return jobs.findByRecruiterIdOrderByCreatedAtDesc(me().getId()).stream()
                .map(j -> mapper.job(j, true, applications.countByJobId(j.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public JobResponse myJob(Long id) {
        Job j = ownedJob(id);
        return mapper.job(j, true, applications.countByJobId(id));
    }

    // ---------- applications ----------
    @Transactional(readOnly = true)
    public List<ApplicationResponse> applications(Long jobId) {
        Long rid = me().getId();
        List<JobApplication> list = jobId == null
                ? applications.findByJobRecruiterIdOrderByAppliedAtDesc(rid)
                : applications.findByJobIdAndJobRecruiterIdOrderByAppliedAtDesc(jobId, rid);
        return list.stream().map(mapper::application).toList();
    }

    @Transactional(readOnly = true)
    public ApplicationResponse application(Long id) { return mapper.application(ownedApplication(id)); }

    public ApplicationResponse updateStatus(Long id, StatusUpdate r) {
        JobApplication a = ownedApplication(id);
        if (r.status() == ApplicationStatus.INTERVIEW_SCHEDULED) {
            throw new BadRequestException("Use the interview scheduling form to schedule an interview.");
        }
        a.setStatus(r.status());
        a.setUpdatedAt(LocalDateTime.now());
        notifications.notify(a.getCandidate().getUser(),
                "Your application for \"" + a.getJob().getTitle() + "\" is now: " + r.status().name().replace('_', ' ') + ".");
        audit.log(a.getJob().getRecruiter().getUser(), "APPLICATION_STATUS", "JobApplication", a.getId(), r.status().name());
        return mapper.application(a);
    }

    public ApplicationResponse scheduleInterview(Long id, InterviewRequest r) {
        JobApplication a = ownedApplication(id);
        a.setInterviewAt(r.interviewAt());
        a.setInterviewNotes(blank(r.notes()));
        a.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        a.setUpdatedAt(LocalDateTime.now());
        notifications.notify(a.getCandidate().getUser(),
                "Interview scheduled for \"" + a.getJob().getTitle() + "\" on " + r.interviewAt().toString().replace('T', ' ') + ".");
        audit.log(a.getJob().getRecruiter().getUser(), "INTERVIEW_SCHEDULED", "JobApplication", a.getId(), r.interviewAt().toString());
        return mapper.application(a);
    }

    @Transactional(readOnly = true)
    public FileDownload candidateResume(Long applicationId) {
        CandidateProfile c = ownedApplication(applicationId).getCandidate();
        if (c.getResumeFile() == null) throw new ResourceNotFoundException("This candidate has not uploaded a resume.");
        return new FileDownload(files.load(c.getResumeFile()), c.getResumeOriginalName());
    }

    // ---------- helpers ----------
    private Job ownedJob(Long id) {
        Job j = jobs.findById(id).orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (!j.getRecruiter().getId().equals(me().getId())) throw new ResourceNotFoundException("Job not found");
        return j;
    }

    private JobApplication ownedApplication(Long id) {
        JobApplication a = applications.findById(id).orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!a.getJob().getRecruiter().getId().equals(me().getId())) throw new ResourceNotFoundException("Application not found");
        return a;
    }

    private static void apply(Job j, JobRequest r) {
        j.setTitle(r.title().trim());
        j.setDescription(r.description().trim());
        j.setLocation(r.location().trim());
        j.setSalaryRange(blank(r.salaryRange()));
        j.setJobType(blank(r.jobType()));
        j.setClosesAt(r.closesAt());
    }

    private static String blank(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
