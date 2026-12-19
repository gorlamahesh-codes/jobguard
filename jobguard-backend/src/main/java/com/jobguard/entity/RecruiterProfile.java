package com.jobguard.entity;

import com.jobguard.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "recruiter_profiles", indexes = @Index(name = "idx_recruiter_status", columnList = "verification_status"))
@Getter @Setter @NoArgsConstructor
public class RecruiterProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;
    @Column(name = "company_website", length = 200)
    private String companyWebsite;
    @Column(name = "official_email", length = 150)
    private String officialEmail;
    @Column(name = "registration_number", length = 60)
    private String registrationNumber;
    @Column(length = 1000)
    private String about;

    /** One document per line, formatted "storedName|originalName". */
    @Column(name = "document_paths", columnDefinition = "TEXT")
    private String documentPaths;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 20)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Column(name = "admin_remarks", length = 500)
    private String adminRemarks;
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
