package com.ringivo.dto;

import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;

import java.time.LocalDate;

public record SubscriptionStatusResponse(
        SubscriptionPlan plan,
        ClinicStatus status,
        LocalDate trialStartDate,
        LocalDate trialEndDate,
        LocalDate subscriptionStartDate,
        LocalDate subscriptionEndDate,
        long remainingDays,
        boolean active
) {}

