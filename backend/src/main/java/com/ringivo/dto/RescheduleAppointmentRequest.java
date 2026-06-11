package com.ringivo.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record RescheduleAppointmentRequest(
        @NotNull @FutureOrPresent OffsetDateTime startAt,
        @Min(5) @Max(240) Integer durationMinutes
) {
}
