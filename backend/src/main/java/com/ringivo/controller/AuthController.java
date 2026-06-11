package com.ringivo.controller;

import com.ringivo.dto.AuthResponse;
import com.ringivo.dto.LoginRequest;
import com.ringivo.dto.LogoutRequest;
import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.RefreshTokenRequest;
import com.ringivo.dto.RegisterRequest;
import com.ringivo.dto.RegisterResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.UserAccount;
import com.ringivo.repository.UserAccountRepository;
import com.ringivo.service.AuthService;
import com.ringivo.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    private final AuthService authService;
    private final RegistrationService registrationService;
    private final UserAccountRepository userAccountRepository;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for email: {}", request.email());
        try {
            AuthResponse response = authService.login(request);
            log.info("Login successful for email: {}", request.email());
            return response;
        } catch (Exception e) {
            log.error("Login failed for email: {}. Error: {}", request.email(), e.getMessage());
            throw e;
        }
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request) {
        // Register clinic with admin user and trial
        Clinic clinic = registrationService.registerClinic(request);

        // Auto-login with provided credentials
        AuthResponse authResponse = authService.login(new LoginRequest(request.email(), request.password()));

        // Get the created admin user
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(request.email()).orElseThrow();

        return new RegisterResponse(
            clinic.getId(),
            user.getId(),
            clinic.getName(),
            authResponse.accessToken(),
            authResponse.refreshToken(),
            authResponse.expiresInSeconds(),
            authResponse.user()
        );
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request);
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.refreshToken());
        return ResponseEntity.ok(new MessageResponse("Logged out"));
    }
}
