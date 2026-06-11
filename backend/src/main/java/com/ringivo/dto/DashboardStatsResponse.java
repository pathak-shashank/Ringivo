package com.ringivo.dto;

import java.time.LocalDate;
import java.util.UUID;

public record DashboardStatsResponse(
    long activeClinics,
    long suspendedClinics,
    long activeTrialClinics,
    long expiredTrialClinics,
    long paidActiveClinics,
    long totalAppointments,
    long totalMissedCalls,
    long recoveredCalls,
    double conversionRate
) {}

