package com.jobguard.repository;

import com.jobguard.entity.JobReport;
import com.jobguard.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobReportRepository extends JpaRepository<JobReport, Long> {
    List<JobReport> findAllByOrderByCreatedAtDesc();
    List<JobReport> findByStatusOrderByCreatedAtDesc(ReportStatus status);
    long countByStatus(ReportStatus status);
}
