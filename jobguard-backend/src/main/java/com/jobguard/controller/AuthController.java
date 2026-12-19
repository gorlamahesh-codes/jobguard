package com.jobguard.controller;

import com.jobguard.dto.request.Requests.*;
import com.jobguard.dto.response.Responses.AuthResponse;
import com.jobguard.dto.response.Responses.MessageResponse;
import com.jobguard.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody Register r) { return auth.register(r); }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody Login r) { return auth.login(r); }

    @PostMapping("/forgot-password")
    public MessageResponse forgot(@Valid @RequestBody ForgotPassword r) { return auth.forgotPassword(r); }

    @PostMapping("/reset-password")
    public MessageResponse reset(@Valid @RequestBody ResetPassword r) { return auth.resetPassword(r); }

    @PostMapping("/change-password")
    public MessageResponse change(@Valid @RequestBody ChangePassword r) { return auth.changePassword(r); }
}
