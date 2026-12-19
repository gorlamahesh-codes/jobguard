package com.jobguard.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "candidate_profiles")
@Getter @Setter @NoArgsConstructor
public class CandidateProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 20)
    private String phone;
    @Column(length = 100)
    private String location;
    @Column(length = 1000)
    private String skills;
    @Column(length = 200)
    private String education;
    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "resume_file", length = 100)
    private String resumeFile;
    @Column(name = "resume_original_name", length = 200)
    private String resumeOriginalName;
}
