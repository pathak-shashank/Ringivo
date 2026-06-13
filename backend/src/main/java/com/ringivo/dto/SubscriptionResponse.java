package com.ringivo.dto;

import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;
import java.time.LocalDate;

public record SubscriptionResponse(
    java.util.UUID id,
    java.util.UUID clinicId,
    SubscriptionPlan plan,
    ClinicStatus status,
    LocalDate startDate,
    LocalDate endDate
) {}
