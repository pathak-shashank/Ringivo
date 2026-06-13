package com.ringivo.service;

import com.ringivo.config.JwtProperties;
import com.ringivo.dto.AuthResponse;
import com.ringivo.dto.LoginRequest;
import com.ringivo.dto.RefreshTokenRequest;
import com.ringivo.dto.UserProfileResponse;
import com.ringivo.entity.RefreshToken;
import com.ringivo.entity.UserAccount;
import com.ringivo.exception.BadRequestException;
import com.ringivo.exception.UnauthorizedException;
import com.ringivo.repository.RefreshTokenRepository;
import com.ringivo.repository.UserAccountRepository;
import com.ringivo.security.JwtService;
import com.ringivo.security.UserPrincipal;
import com.ringivo.util.HashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserAccountRepository userAccountRepository;
    private final SubscriptionService subscriptionService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public AuthResponse login(LoginRequest request) {
        log.debug("Attempting to authenticate user: {}", request.email());
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            log.debug("Authentication successful for user: {}", request.email());
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            log.warn("Bad credentials for user: {}", request.email());
            throw new UnauthorizedException("Invalid email or password");
        } catch (org.springframework.security.authentication.DisabledException e) {
            log.warn("User account is disabled: {}", request.email());
            throw new UnauthorizedException("Account is disabled");
        } catch (org.springframework.security.core.AuthenticationException e) {
            log.error("Authentication failed for user: {}. Error: {}", request.email(), e.getMessage());
            throw new UnauthorizedException("Authentication failed: " + e.getMessage());
        }

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        UserAccount account = userAccountRepository.findByEmailIgnoreCase(principal.email())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        // Validate clinic has active subscription (unless SUPER_ADMIN)
        if (account.getClinic() != null && !account.getRole().equals(com.ringivo.entity.Role.SUPER_ADMIN)) {
            try {
                subscriptionService.validateActive(account.getClinic());
            } catch (BadRequestException e) {
                log.error("Subscription validation failed during login for user: {}. Clinic ID: {}. Error: {}", 
                    account.getEmail(), account.getClinic().getId(), e.getMessage());
                throw new UnauthorizedException(e.getMessage());
            }
        }

        String refreshToken = issueRefreshToken(account);
        return response(principal, refreshToken);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken existing = refreshTokenRepository.findByTokenHash(HashUtil.sha256(request.refreshToken()))
                .filter(token -> !token.isRevoked())
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new UnauthorizedException("Refresh token is invalid or expired"));
        existing.setRevoked(true);
        String replacement = issueRefreshToken(existing.getUser());
        return response(UserPrincipal.from(existing.getUser()), replacement);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.findByTokenHash(HashUtil.sha256(refreshToken))
                .ifPresent(token -> token.setRevoked(true));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse profile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new UnauthorizedException("Authentication required");
        }
        UserAccount account = userAccountRepository.findByEmailIgnoreCase(principal.email())
                .orElseThrow(() -> new UnauthorizedException("Authentication required"));
        return toProfile(account);
    }

    @Transactional
    public AuthResponse impersonate(java.util.UUID clinicId) {
        UserAccount admin = userAccountRepository.findByClinicIdAndRole(clinicId, com.ringivo.entity.Role.CLINIC_ADMIN)
                .orElseThrow(() -> new BadRequestException("Clinic admin not found"));

        log.info("Impersonating clinic: {} via admin user: {}", clinicId, admin.getEmail());

        String refreshToken = issueRefreshToken(admin);
        return response(UserPrincipal.from(admin), refreshToken);
    }

    private AuthResponse response(UserPrincipal principal, String refreshToken) {
        UserAccount account = userAccountRepository.findByEmailIgnoreCase(principal.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        return new AuthResponse(
                jwtService.createAccessToken(UserPrincipal.from(account)),
                refreshToken,
                jwtProperties.accessTokenMinutes() * 60,
                toProfile(account)
        );
    }

    private String issueRefreshToken(UserAccount account) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(account);
        refreshToken.setTokenHash(HashUtil.sha256(token));
        refreshToken.setExpiresAt(Instant.now().plusSeconds(jwtProperties.refreshTokenDays() * 24 * 60 * 60));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
        return token;
    }

    private UserProfileResponse toProfile(UserAccount account) {
        return new UserProfileResponse(
                account.getId(),
                account.getClinic() == null ? null : account.getClinic().getId(),
                account.getClinic() == null ? null : account.getClinic().getName(),
                account.getName(),
                account.getEmail(),
                account.getRole()
        );
    }
}
