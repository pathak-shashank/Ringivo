package com.ringivo.dto;

import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;

import java.time.LocalDate;
import java.util.UUID;

public record ClinicResponse(
        UUID id,
        String name,
        String phone,
        String whatsappNumber,
        String email,
        String ownerName,
        String specialization,
        Integer numberOfDoctors,
        String address,
        String timezone,
        boolean active,
        SubscriptionPlan subscriptionPlan,
        ClinicStatus status,
        LocalDate trialStartDate,
        LocalDate trialEndDate,
        LocalDate subscriptionStartDate,
        LocalDate subscriptionEndDate
) {
}
