package com.jobguard.dto.request;

import com.jobguard.enums.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** All request bodies, grouped as nested records. */
public final class Requests {
    private Requests() {}

    public static final String PASSWORD_RULE = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$";
    public static final String PASSWORD_MSG = "Password must be 8-64 characters and contain a letter and a digit";

    public record Register(
            @NotBlank @Size(max = 120) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Pattern(regexp = PASSWORD_RULE, message = PASSWORD_MSG) String password,
            @NotNull Role role,
            @Size(max = 150) String companyName,
            @Size(max = 200) String companyWebsite,
            @Email @Size(max = 150) String officialEmail) {}

    public record Login(@NotBlank @Email String email, @NotBlank String password) {}

    public record ForgotPassword(@NotBlank @Email String email) {}

    public record ResetPassword(@NotBlank String token,
                                @NotBlank @Pattern(regexp = PASSWORD_RULE, message = PASSWORD_MSG) String newPassword) {}

    public record ChangePassword(@NotBlank String currentPassword,
                                 @NotBlank @Pattern(regexp = PASSWORD_RULE, message = PASSWORD_MSG) String newPassword) {}

    public record CandidateProfileUpdate(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 20) String phone,
            @Size(max = 100) String location,
            @Size(max = 1000) String skills,
            @Size(max = 200) String education,
            @Min(0) @Max(60) Integer experienceYears) {}

    public record CompanyUpdate(
            @NotBlank @Size(max = 150) String companyName,
            @Size(max = 200) String companyWebsite,
            @Email @Size(max = 150) String officialEmail,
            @Size(max = 60) String registrationNumber,
            @Size(max = 1000) String about) {}

    public record JobRequest(
            @NotBlank @Size(max = 150) String title,
            @NotBlank @Size(min = 30, max = 5000, message = "Description must be 30-5000 characters") String description,
            @NotBlank @Size(max = 100) String location,
            @Size(max = 60) String salaryRange,
            @Size(max = 40) String jobType,
            @FutureOrPresent LocalDate closesAt) {}

    public record ApplyRequest(@Size(max = 1000) String coverNote) {}

    public record StatusUpdate(@NotNull ApplicationStatus status) {}

    public record InterviewRequest(@NotNull @Future LocalDateTime interviewAt, @Size(max = 500) String notes) {}

    public record VerifyJobRequest(
            @Size(max = 1000) String jobUrl,
            @NotBlank @Size(max = 150) String companyName,
            @NotBlank @Size(max = 150) String jobTitle,
            @Size(max = 100) String location,
            @Size(max = 100) String salary,
            @Email @Size(max = 150) String recruiterEmail,
            @NotNull JobSource jobSource,
            @Size(max = 5000) String description,
            boolean feeRequested,
            @Size(max = 500) String feeDetails) {}

    public record ReportJobRequest(@NotNull Long externalJobId,
                                   @NotBlank @Size(min = 10, max = 2000, message = "Reason must be 10-2000 characters") String reason) {}

    public record DecisionRequest(@Size(max = 500) String remarks) {}

    public record ReportUpdate(@NotNull ReportStatus status, @Size(max = 2000) String adminNotes) {}
}
