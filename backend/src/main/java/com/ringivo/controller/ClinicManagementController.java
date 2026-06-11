package com.ringivo.controller;

import com.ringivo.dto.ClinicExpiringTrialsResponse;
import com.ringivo.dto.DashboardStatsResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.dto.RevenueReportResponse;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.service.ClinicDashboardService;
import com.ringivo.service.ClinicService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Admin-only endpoints for clinic management and analytics
 * Accessible only to SUPER_ADMIN role
 */
@RestController
@RequestMapping("/api/admin/clinics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class ClinicManagementController {
    private final ClinicService clinicService;
    private final ClinicDashboardService dashboardService;

    /**
     * Get comprehensive dashboard statistics
     * GET /api/admin/clinics/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponse> getStats() {
        DashboardStatsResponse stats = dashboardService.getStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Get clinics with trials expiring soon
     * GET /api/admin/clinics/expiring-trials?days=7
     */
    @GetMapping("/expiring-trials")
    public ResponseEntity<List<ClinicExpiringTrialsResponse>> getExpiringTrials(
            @RequestParam(defaultValue = "7") int days) {
        List<ClinicExpiringTrialsResponse> results = dashboardService.getExpiringTrials(days);
        return ResponseEntity.ok(results);
    }

    /**
     * Get revenue report
     * GET /api/admin/clinics/revenue
     */
    @GetMapping("/revenue")
    public ResponseEntity<RevenueReportResponse> getRevenue() {
        RevenueReportResponse revenue = dashboardService.getRevenueReport();
        return ResponseEntity.ok(revenue);
    }

    /**
     * Get total clinic count
     * GET /api/admin/clinics/count
     */
    @GetMapping("/count")
    public ResponseEntity<Long> getTotalClinicCount() {
        long count = dashboardService.getTotalClinics();
        return ResponseEntity.ok(count);
    }

    /**
     * Get total monthly revenue
     * GET /api/admin/clinics/monthly-revenue
     */
    @GetMapping("/monthly-revenue")
    public ResponseEntity<Double> getMonthlyRevenue() {
        double revenue = dashboardService.getTotalMonthlyRevenue();
        return ResponseEntity.ok(revenue);
    }

    /**
     * List clinics with optional filters
     * GET /api/admin/clinics?status=ACTIVE&plan=STARTER&page=0&size=20
     */
    @GetMapping
    public ResponseEntity<PageResponse<?>> listClinicsWithFilters(
            @RequestParam(required = false) ClinicStatus status,
            @RequestParam(required = false) SubscriptionPlan plan,
            @PageableDefault(size = 20) Pageable pageable) {

        // Build filtering logic
        if (status != null && plan != null) {
            // Filter by both status and plan
            throw new UnsupportedOperationException("Filtering by both status and plan is not yet implemented");
        } else if (status != null) {
            // Filter by status only
            throw new UnsupportedOperationException("Filtering by status is not yet implemented");
        } else if (plan != null) {
            // Filter by plan only
            throw new UnsupportedOperationException("Filtering by plan is not yet implemented");
        }

        // Return all clinics if no filters
        return ResponseEntity.ok(clinicService.list(pageable));
    }
}

