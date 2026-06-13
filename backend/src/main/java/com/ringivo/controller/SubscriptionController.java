package com.ringivo.controller;

import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.SubscriptionResponse;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.Subscription;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Admin endpoints for subscription management
 */
@RestController
@RequestMapping("/api/admin/subscriptions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @GetMapping
    public ResponseEntity<List<SubscriptionResponse>> listAll() {
        return ResponseEntity.ok(subscriptionService.listAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList()));
    }

    @PutMapping("/{clinicId}")
    public ResponseEntity<MessageResponse> update(
            @PathVariable UUID clinicId,
            @RequestParam SubscriptionPlan plan,
            @RequestParam ClinicStatus status,
            @RequestParam LocalDate endDate) {
        subscriptionService.updateSubscription(clinicId, plan, status, endDate);
        return ResponseEntity.ok(new MessageResponse("Subscription updated"));
    }

    @PostMapping("/{clinicId}/extend-trial")
    public ResponseEntity<MessageResponse> extendTrial(
            @PathVariable UUID clinicId,
            @RequestParam int additionalDays) {
        subscriptionService.extendTrial(clinicId, additionalDays);
        return ResponseEntity.ok(new MessageResponse("Trial extended"));
    }

    @PostMapping("/{clinicId}/upgrade")
    public ResponseEntity<MessageResponse> upgrade(
            @PathVariable UUID clinicId,
            @RequestParam SubscriptionPlan plan,
            @RequestParam int durationDays) {
        subscriptionService.upgrade(clinicId, plan, durationDays);
        return ResponseEntity.ok(new MessageResponse("Upgraded to " + plan));
    }

    @PostMapping("/{clinicId}/downgrade")
    public ResponseEntity<MessageResponse> downgrade(
            @PathVariable UUID clinicId,
            @RequestParam SubscriptionPlan plan,
            @RequestParam int durationDays) {
        // For simplicity, upgrade and downgrade can use the same logic in this implementation
        subscriptionService.upgrade(clinicId, plan, durationDays);
        return ResponseEntity.ok(new MessageResponse("Downgraded to " + plan));
    }

    private SubscriptionResponse toResponse(Subscription s) {
        return new SubscriptionResponse(s.getId(), s.getClinicId(), s.getPlan(), s.getStatus(), s.getStartDate(), s.getEndDate());
    }
}
