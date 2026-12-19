package com.jobguard.repository;

import com.jobguard.entity.RecruiterProfile;
import com.jobguard.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecruiterProfileRepository extends JpaRepository<RecruiterProfile, Long> {
    Optional<RecruiterProfile> findByUserId(Long userId);
    List<RecruiterProfile> findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus status);
    List<RecruiterProfile> findAllByOrderByCreatedAtDesc();
    long countByVerificationStatus(VerificationStatus status);
    boolean existsByCompanyNameIgnoreCaseAndVerificationStatus(String companyName, VerificationStatus status);
    boolean existsByOfficialEmailIgnoreCaseAndVerificationStatus(String email, VerificationStatus status);
    boolean existsByOfficialEmailEndingWithIgnoreCaseAndVerificationStatus(String suffix, VerificationStatus status);
}
