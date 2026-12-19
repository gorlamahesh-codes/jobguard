package com.jobguard.repository;

import com.jobguard.entity.VerificationReport;
import com.jobguard.enums.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VerificationReportRepository extends JpaRepository<VerificationReport, Long> {
    List<VerificationReport> findByExternalJobIdOrderByCreatedAtDesc(Long externalJobId);
    Optional<VerificationReport> findFirstByExternalJobIdOrderByCreatedAtDesc(Long externalJobId);
    List<VerificationReport> findByExternalJobUserIdOrderByCreatedAtDesc(Long userId);
    List<VerificationReport> findTop200ByOrderByCreatedAtDesc();
    long countByRiskLevel(RiskLevel level);
}
