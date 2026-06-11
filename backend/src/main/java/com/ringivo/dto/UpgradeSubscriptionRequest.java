package com.ringivo.dto;

import com.ringivo.entity.SubscriptionPlan;
import jakarta.validation.constraints.NotNull;

public record UpgradeSubscriptionRequest(
        @NotNull(message = "Plan cannot be null")
        SubscriptionPlan plan,
        
        @NotNull(message = "Duration days cannot be null")
        Integer durationDays
) {}

