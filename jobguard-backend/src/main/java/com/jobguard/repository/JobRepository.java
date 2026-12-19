package com.jobguard.repository;

import com.jobguard.entity.Job;
import com.jobguard.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);
    List<Job> findByRecruiterIdAndStatus(Long recruiterId, JobStatus status);
    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);
    List<Job> findAllByOrderByCreatedAtDesc();
    long countByStatus(JobStatus status);
    long countByRecruiterId(Long recruiterId);
    long countByRecruiterIdAndStatus(Long recruiterId, JobStatus status);

    @Query("select j from Job j where j.status = com.jobguard.enums.JobStatus.ACTIVE "
            + "and j.recruiter.user.enabled = true "
            + "and (j.closesAt is null or j.closesAt >= :today) "
            + "and (lower(j.title) like lower(concat('%', :q, '%')) "
            + "     or lower(j.recruiter.companyName) like lower(concat('%', :q, '%')) "
            + "     or lower(j.description) like lower(concat('%', :q, '%'))) "
            + "and lower(j.location) like lower(concat('%', :loc, '%')) "
            + "order by j.createdAt desc")
    List<Job> searchActive(@Param("q") String q, @Param("loc") String loc, @Param("today") LocalDate today);
}
