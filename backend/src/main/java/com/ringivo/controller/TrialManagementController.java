package com.ringivo.controller;

import com.ringivo.dto.ClinicExpiringTrialsResponse;
import com.ringivo.dto.MessageResponse;
import com.ringivo.service.TrialManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Trial management endpoints for SUPER_ADMIN
 */
@RestController
@RequestMapping("/api/admin/trials")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class TrialManagementController {
    private final TrialManagementService trialManagementService;

    /**
     * Get clinics with trials expiring within specified days
     * GET /api/admin/trials/expiring?daysUntilExpiry=7
     */
    @GetMapping("/expiring")
    public ResponseEntity<List<ClinicExpiringTrialsResponse>> getExpiringTrials(
            @RequestParam(defaultValue = "7") int daysUntilExpiry) {
        List<ClinicExpiringTrialsResponse> results = trialManagementService.getExpiringTrials(daysUntilExpiry);
        return ResponseEntity.ok(results);
    }

    /**
     * Extend trial for a clinic
     * POST /api/admin/trials/{clinicId}/extend?additionalDays=7
     */
    @PostMapping("/{clinicId}/extend")
    public ResponseEntity<MessageResponse> extendTrial(
            @PathVariable UUID clinicId,
            @RequestParam int additionalDays) {
        trialManagementService.extendTrial(clinicId, additionalDays);
        return ResponseEntity.ok(new MessageResponse("Trial extended by " + additionalDays + " days"));
    }

    /**
     * Get trial statistics
     * GET /api/admin/trials/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<TrialManagementService.TrialStatistics> getTrialStats() {
        TrialManagementService.TrialStatistics stats = trialManagementService.getTrialStatistics();
        return ResponseEntity.ok(stats);
    }
}

