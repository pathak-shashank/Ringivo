package com.ringivo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ClinicSettingsRequest(
        @NotBlank String workingHoursStart,
        @NotBlank String workingHoursEnd,
        @Min(5) @Max(240) int slotDurationMinutes,
        @Min(1) @Max(500) int dailyAppointmentLimit,
        @Min(1) @Max(50) int concurrentAppointmentLimit,
        @NotBlank String googleReviewLink
) {
}
