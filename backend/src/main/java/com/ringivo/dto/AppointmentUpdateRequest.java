package com.ringivo.dto;

import com.ringivo.entity.AppointmentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record AppointmentUpdateRequest(
        OffsetDateTime startAt,
        @Min(5) @Max(240) Integer durationMinutes,
        AppointmentStatus status,
        @Size(max = 300) String reason,
        @Size(max = 2000) String notes
) {
}
