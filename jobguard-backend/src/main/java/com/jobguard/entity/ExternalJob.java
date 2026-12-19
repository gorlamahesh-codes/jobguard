package com.jobguard.entity;

import com.jobguard.enums.JobSource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "external_jobs", indexes = @Index(name = "idx_external_user", columnList = "user_id"))
@Getter @Setter @NoArgsConstructor
public class ExternalJob {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "job_url", length = 1000)
    private String jobUrl;
    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;
    @Column(name = "job_title", nullable = false, length = 150)
    private String jobTitle;
    @Column(length = 100)
    private String location;
    @Column(length = 100)
    private String salary;
    @Column(name = "recruiter_email", length = 150)
    private String recruiterEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_source", nullable = false, length = 20)
    private JobSource jobSource;

    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "fee_requested", nullable = false)
    private boolean feeRequested;
    @Column(name = "fee_details", length = 500)
    private String feeDetails;
    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();
}
