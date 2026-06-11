package com.ringivo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RenewSubscriptionRequest(
        @NotNull(message = "Duration days cannot be null")
        @Positive(message = "Duration days must be positive")
        Integer durationDays
) {}

