package com.ringivo.service;

import com.ringivo.dto.ClinicExpiringTrialsResponse;
import com.ringivo.dto.DashboardStatsResponse;
import com.ringivo.dto.RevenueByPlanDto;
import com.ringivo.dto.RevenueReportResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.repository.MissedCallRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClinicDashboardService {
    private final ClinicRepository clinicRepository;
    private final AppointmentRepository appointmentRepository;
    private final MissedCallRepository missedCallRepository;

    // Pricing for each plan (in USD/month for calculation purpose)
    private static final double STARTER_PRICE = 99.0;
    private static final double PROFESSIONAL_PRICE = 199.0;
    private static final double ENTERPRISE_PRICE = 499.0;

    /**
     * Get comprehensive dashboard statistics
     */
    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        // Clinic counts by status and plan
        long activeClinics = clinicRepository.countByStatus(ClinicStatus.ACTIVE);
        long suspendedClinics = clinicRepository.countByStatus(ClinicStatus.SUSPENDED);
        long expiredTrialClinics = clinicRepository.countByStatus(ClinicStatus.EXPIRED_TRIAL);

        long activeTrialClinics = clinicRepository.countBySubscriptionPlanAndStatus(
            SubscriptionPlan.TRIAL, ClinicStatus.ACTIVE);
        long paidActiveClinics = activeClinics - activeTrialClinics;

        // Appointment stats
        long totalAppointments = appointmentRepository.count();

        // Missed call stats
        long totalMissedCalls = missedCallRepository.count();
        long recoveredCalls = missedCallRepository.countByRecovered(true);

        // Conversion rate (recovered / total missed calls)
        double conversionRate = totalMissedCalls > 0
            ? (double) recoveredCalls / totalMissedCalls * 100
            : 0.0;

        return new DashboardStatsResponse(
            activeClinics,
            suspendedClinics,
            activeTrialClinics,
            expiredTrialClinics,
            paidActiveClinics,
            totalAppointments,
            totalMissedCalls,
            recoveredCalls,
            conversionRate
        );
    }

    /**
     * Get revenue breakdown by subscription plan
     */
    @Transactional(readOnly = true)
    public RevenueReportResponse getRevenueReport() {
        List<RevenueByPlanDto> revenueByPlan = new ArrayList<>();

        // STARTER plan
        long starterCount = clinicRepository.countBySubscriptionPlanAndStatus(
            SubscriptionPlan.STARTER, ClinicStatus.ACTIVE);
        revenueByPlan.add(new RevenueByPlanDto(
            SubscriptionPlan.STARTER,
            starterCount,
            starterCount * STARTER_PRICE
        ));

        // PROFESSIONAL plan
        long professionalCount = clinicRepository.countBySubscriptionPlanAndStatus(
            SubscriptionPlan.PROFESSIONAL, ClinicStatus.ACTIVE);
        revenueByPlan.add(new RevenueByPlanDto(
            SubscriptionPlan.PROFESSIONAL,
            professionalCount,
            professionalCount * PROFESSIONAL_PRICE
        ));

        // ENTERPRISE plan
        long enterpriseCount = clinicRepository.countBySubscriptionPlanAndStatus(
            SubscriptionPlan.ENTERPRISE, ClinicStatus.ACTIVE);
        revenueByPlan.add(new RevenueByPlanDto(
            SubscriptionPlan.ENTERPRISE,
            enterpriseCount,
            enterpriseCount * ENTERPRISE_PRICE
        ));

        // Calculate MRR and ARR
        double estimatedMRR = revenueByPlan.stream()
            .mapToDouble(RevenueByPlanDto::estimatedMonthlyRevenue)
            .sum();
        double estimatedARR = estimatedMRR * 12;

        return new RevenueReportResponse(revenueByPlan, estimatedMRR, estimatedARR);
    }

    /**
     * Get clinics with trials expiring soon
     */
    @Transactional(readOnly = true)
    public List<ClinicExpiringTrialsResponse> getExpiringTrials(int daysUntilExpiry) {
        LocalDate cutoff = LocalDate.now().plusDays(daysUntilExpiry);

        List<Clinic> expiringClinics = clinicRepository.findExpiringTrials(
            SubscriptionPlan.TRIAL,
            cutoff,
            ClinicStatus.ACTIVE
        );

        return expiringClinics.stream()
            .map(clinic -> new ClinicExpiringTrialsResponse(
                clinic.getId(),
                clinic.getName(),
                clinic.getTrialEndDate(),
                (int) ChronoUnit.DAYS.between(LocalDate.now(), clinic.getTrialEndDate())
            ))
            .collect(Collectors.toList());
    }

    /**
     * Get all active clinics stats including growth
     */
    @Transactional(readOnly = true)
    public long getTotalClinics() {
        return clinicRepository.count();
    }

    /**
     * Get total paid subscriptions revenue
     */
    @Transactional(readOnly = true)
    public double getTotalMonthlyRevenue() {
        return getRevenueReport().estimatedMRR();
    }
}

