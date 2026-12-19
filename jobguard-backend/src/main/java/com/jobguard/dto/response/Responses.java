package com.jobguard.dto.response;

import com.jobguard.enums.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** All response bodies, grouped as nested records. Entities are never returned directly. */
public final class Responses {
    private Responses() {}

    public record AuthResponse(String token, String role, String fullName, String email) {}
    public record MessageResponse(String message) {}
    public record UserResponse(Long id, String fullName, String email, Role role, boolean enabled, LocalDateTime createdAt) {}

    public record CandidateProfileResponse(Long id, String fullName, String email, String phone, String location,
                                           String skills, String education, Integer experienceYears,
                                           String resumeName, boolean hasResume) {}

    public record DocumentInfo(String storedName, String originalName) {}

    public record CompanyResponse(Long id, Long userId, String recruiterName, String recruiterEmail, String companyName,
                                  String companyWebsite, String officialEmail, String registrationNumber, String about,
                                  VerificationStatus verificationStatus, String adminRemarks, LocalDateTime verifiedAt,
                                  List<DocumentInfo> documents, boolean accountEnabled, LocalDateTime createdAt) {}

    public record JobResponse(Long id, String title, String description, String location, String salaryRange,
                              String jobType, JobStatus status, LocalDate closesAt, LocalDateTime createdAt,
                              String companyName, String companyWebsite, boolean companyVerified,
                              String adminRemarks, Long applicantCount) {}

    public record ApplicationResponse(Long id, Long jobId, String jobTitle, String companyName, ApplicationStatus status,
                                      String coverNote, LocalDateTime interviewAt, String interviewNotes,
                                      LocalDateTime appliedAt, String candidateName, String candidateEmail,
                                      String candidatePhone, String candidateLocation, String candidateSkills,
                                      String candidateEducation, Integer candidateExperienceYears, boolean hasResume) {}

    public record IndicatorDto(String code, String title, int points, String explanation) {}

    public record VerificationReportResponse(Long id, int riskScore, RiskLevel riskLevel, String verificationStatus,
                                             List<IndicatorDto> indicators, String explanation,
                                             List<String> recommendations, String disclaimer, LocalDateTime createdAt) {}

    public record ExternalJobResponse(Long id, String jobUrl, String companyName, String jobTitle, String location,
                                      String salary, String recruiterEmail, JobSource jobSource, String description,
                                      boolean feeRequested, String feeDetails, LocalDateTime submittedAt,
                                      VerificationReportResponse latestReport, List<VerificationReportResponse> reports) {}

    public record JobReportResponse(Long id, Long externalJobId, String jobTitle, String companyName, String jobUrl,
                                    String reportedByName, String reportedByEmail, String reason, ReportStatus status,
                                    String adminNotes, LocalDateTime createdAt, RiskLevel latestRiskLevel, Integer latestRiskScore) {}

    public record NotificationResponse(Long id, String message, boolean seen, LocalDateTime createdAt) {}

    public record AuditLogResponse(Long id, String userEmail, String action, String entityType, Long entityId,
                                   String details, String ipAddress, LocalDateTime createdAt) {}

    public record VerificationRow(Long reportId, Long externalJobId, String candidateEmail, String companyName,
                                  String jobTitle, JobSource jobSource, int riskScore, RiskLevel riskLevel, LocalDateTime createdAt) {}

    public record CandidateDashboard(long totalVerified, long lowRisk, long mediumRisk, long highRisk,
                                     List<ExternalJobResponse> recentVerifications, List<JobResponse> recommendedJobs,
                                     List<ApplicationResponse> recentApplications) {}

    public record RecruiterDashboard(long totalJobs, long activeJobs, long pendingJobs, long totalApplications,
                                     long shortlisted, VerificationStatus verificationStatus, String companyName,
                                     List<ApplicationResponse> recentApplications) {}

    public record AdminDashboard(long totalUsers, long totalCandidates, long totalRecruiters, long verifiedRecruiters,
                                 long pendingRecruiters, long totalJobs, long pendingJobApprovals, long totalVerifications,
                                 long highRiskVerifications, long openJobReports, List<AuditLogResponse> recentActivity) {}

    public record AnalyticsResponse(Map<String, Long> verificationByRisk, Map<String, Long> applicationsByStatus,
                                    Map<String, Long> jobsByStatus, Map<String, Long> recruitersByStatus,
                                    Map<String, Long> externalJobsBySource, Map<String, Long> reportsByStatus) {}

    public record PublicStats(long verificationsRun, long verifiedRecruiters, long activeJobs, long suspiciousReports) {}
}
