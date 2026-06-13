package com.ringivo.controller;

import com.ringivo.dto.ClinicRequest;
import com.ringivo.dto.ClinicResponse;
import com.ringivo.security.UserPrincipal;
import com.ringivo.service.ClinicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Self-service clinic profile management for CLINIC_ADMIN
 */
@RestController
@RequestMapping("/api/clinic/profile")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'SUPER_ADMIN')")
public class ClinicProfileController {
    private final ClinicService clinicService;

    @GetMapping
    public ResponseEntity<ClinicResponse> getProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(clinicService.get(principal.clinicId()));
    }

    @PutMapping
    public ResponseEntity<ClinicResponse> updateProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ClinicRequest request) {
        // Ensure clinic admin can only update their own clinic
        return ResponseEntity.ok(clinicService.update(principal.clinicId(), request));
    }
}
