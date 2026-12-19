package com.jobguard.repository;

import com.jobguard.entity.JobApplication;
import com.jobguard.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);
    List<JobApplication> findByCandidateIdOrderByAppliedAtDesc(Long candidateId);
    List<JobApplication> findByJobRecruiterIdOrderByAppliedAtDesc(Long recruiterId);
    List<JobApplication> findByJobIdAndJobRecruiterIdOrderByAppliedAtDesc(Long jobId, Long recruiterId);
    long countByJobId(Long jobId);
    long countByCandidateId(Long candidateId);
    long countByJobRecruiterId(Long recruiterId);
    long countByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status);

    @Query("select a.status, count(a) from JobApplication a group by a.status")
    List<Object[]> countByStatusGrouped();
}
