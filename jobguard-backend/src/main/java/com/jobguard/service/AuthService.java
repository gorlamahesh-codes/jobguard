package com.jobguard.service;

import com.jobguard.dto.request.Requests.*;
import com.jobguard.dto.response.Responses.AuthResponse;
import com.jobguard.dto.response.Responses.MessageResponse;
import com.jobguard.entity.CandidateProfile;
import com.jobguard.entity.RecruiterProfile;
import com.jobguard.entity.User;
import com.jobguard.enums.Role;
import com.jobguard.exception.BadRequestException;
import com.jobguard.exception.ConflictException;
import com.jobguard.exception.ForbiddenException;
import com.jobguard.repository.CandidateProfileRepository;
import com.jobguard.repository.RecruiterProfileRepository;
import com.jobguard.repository.UserRepository;
import com.jobguard.security.JwtService;
import com.jobguard.util.HashUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
@Transactional
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository users;
    private final CandidateProfileRepository candidates;
    private final RecruiterProfileRepository recruiters;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuditService audit;
    private final CurrentUser current;
    private final String frontendUrl;

    public AuthService(UserRepository users, CandidateProfileRepository candidates, RecruiterProfileRepository recruiters,
                       PasswordEncoder encoder, JwtService jwt, AuditService audit, CurrentUser current,
                       @Value("${jobguard.frontend-url:http://localhost:5500}") String frontendUrl) {
        this.users = users; this.candidates = candidates; this.recruiters = recruiters; this.encoder = encoder;
        this.jwt = jwt; this.audit = audit; this.current = current; this.frontendUrl = frontendUrl;
    }

    public AuthResponse register(Register r) {
        if (r.role() == Role.ADMIN) throw new BadRequestException("Admin accounts cannot be self-registered.");
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw new ConflictException("An account with this email already exists.");
        if (r.role() == Role.RECRUITER && (r.companyName() == null || r.companyName().isBlank())) {
            throw new BadRequestException("Company name is required for recruiter registration.");
        }
        User u = new User();
        u.setEmail(email);
        u.setFullName(r.fullName().trim());
        u.setRole(r.role());
        u.setPasswordHash(encoder.encode(r.password()));
        users.save(u);

        if (r.role() == Role.CANDIDATE) {
            CandidateProfile p = new CandidateProfile();
            p.setUser(u);
            candidates.save(p);
        } else {
            RecruiterProfile p = new RecruiterProfile();
            p.setUser(u);
            p.setCompanyName(r.companyName().trim());
            p.setCompanyWebsite(blankToNull(r.companyWebsite()));
            p.setOfficialEmail(blankToNull(r.officialEmail()) == null ? null : r.officialEmail().trim().toLowerCase());
            recruiters.save(p);
        }
        audit.log(u, "USER_REGISTERED", "User", u.getId(), "Role " + u.getRole());
        return new AuthResponse(jwt.generate(u), u.getRole().name(), u.getFullName(), u.getEmail());
    }

    public AuthResponse login(Login r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));
        if (!encoder.matches(r.password(), u.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password.");
        }
        if (!u.isEnabled()) throw new ForbiddenException("This account has been suspended. Please contact support.");
        audit.log(u, "LOGIN", "User", u.getId(), null);
        return new AuthResponse(jwt.generate(u), u.getRole().name(), u.getFullName(), u.getEmail());
    }

    /** Always answers the same message so the endpoint cannot be used to discover registered emails. */
    public MessageResponse forgotPassword(ForgotPassword r) {
        users.findByEmail(r.email().trim().toLowerCase()).ifPresent(u -> {
            byte[] bytes = new byte[32];
            new SecureRandom().nextBytes(bytes);
            String token = HexFormat.of().formatHex(bytes);
            u.setResetTokenHash(HashUtil.sha256Hex(token));
            u.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
            // No email service is configured in this version: the link is printed in the server console (development only).
            log.info("PASSWORD RESET LINK (dev only, valid 30 min): {}/pages/auth/reset-password.html?token={}", frontendUrl, token);
            audit.log(u, "PASSWORD_RESET_REQUESTED", "User", u.getId(), null);
        });
        return new MessageResponse("If an account exists for that email, a password reset link has been generated.");
    }

    public MessageResponse resetPassword(ResetPassword r) {
        User u = users.findByResetTokenHash(HashUtil.sha256Hex(r.token().trim()))
                .filter(x -> x.getResetTokenExpiry() != null && x.getResetTokenExpiry().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BadRequestException("This reset link is invalid or has expired."));
        u.setPasswordHash(encoder.encode(r.newPassword()));
        u.setResetTokenHash(null);
        u.setResetTokenExpiry(null);
        u.setUpdatedAt(LocalDateTime.now());
        audit.log(u, "PASSWORD_RESET", "User", u.getId(), null);
        return new MessageResponse("Password updated. You can now log in.");
    }

    public MessageResponse changePassword(ChangePassword r) {
        User u = current.get();
        if (!encoder.matches(r.currentPassword(), u.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        u.setPasswordHash(encoder.encode(r.newPassword()));
        u.setUpdatedAt(LocalDateTime.now());
        audit.log(u, "PASSWORD_CHANGED", "User", u.getId(), null);
        return new MessageResponse("Password changed successfully.");
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
