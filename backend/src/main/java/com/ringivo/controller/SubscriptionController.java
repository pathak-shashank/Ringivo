package com.ringivo.controller;

import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.RenewSubscriptionRequest;
import com.ringivo.dto.SubscriptionStatusResponse;
import com.ringivo.dto.UpgradeSubscriptionRequest;
import com.ringivo.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    /**
     * Get subscription status for a clinic
     */
    @GetMapping("/{clinicId}/status")
    public SubscriptionStatusResponse getStatus(@PathVariable UUID clinicId) {
        SubscriptionService.SubscriptionStatusDto status = subscriptionService.getStatus(clinicId);
        return new SubscriptionStatusResponse(
                status.plan(),
                status.status(),
                status.trialStartDate(),
                status.trialEndDate(),
                status.subscriptionStartDate(),
                status.subscriptionEndDate(),
                status.remainingDays(),
                status.active()
        );
    }

    /**
     * Upgrade clinic from trial to paid plan
     */
    @PostMapping("/{clinicId}/upgrade")
    public ResponseEntity<MessageResponse> upgrade(
            @PathVariable UUID clinicId,
            @Valid @RequestBody UpgradeSubscriptionRequest request) {
        subscriptionService.upgrade(clinicId, request.plan(), request.durationDays());
        return ResponseEntity.ok(new MessageResponse("Subscription upgraded successfully"));
    }

    /**
     * Renew clinic subscription
     */
    @PostMapping("/{clinicId}/renew")
    public ResponseEntity<MessageResponse> renew(
            @PathVariable UUID clinicId,
            @Valid @RequestBody RenewSubscriptionRequest request) {
        subscriptionService.renew(clinicId, request.durationDays());
        return ResponseEntity.ok(new MessageResponse("Subscription renewed successfully"));
    }

    /**
     * Suspend clinic subscription
     */
    @PutMapping("/{clinicId}/suspend")
    public ResponseEntity<MessageResponse> suspend(@PathVariable UUID clinicId) {
        subscriptionService.suspend(clinicId);
        return ResponseEntity.ok(new MessageResponse("Clinic suspended successfully"));
    }

    /**
     * Activate clinic (after suspension)
     */
    @PutMapping("/{clinicId}/activate")
    public ResponseEntity<MessageResponse> activate(@PathVariable UUID clinicId) {
        subscriptionService.activate(clinicId);
        return ResponseEntity.ok(new MessageResponse("Clinic activated successfully"));
    }

    /**
     * Mark trial as expired
     */
    @PutMapping("/{clinicId}/expire-trial")
    public ResponseEntity<MessageResponse> expireTrial(@PathVariable UUID clinicId) {
        subscriptionService.markTrialExpired(clinicId);
        return ResponseEntity.ok(new MessageResponse("Trial marked as expired"));
    }
}

