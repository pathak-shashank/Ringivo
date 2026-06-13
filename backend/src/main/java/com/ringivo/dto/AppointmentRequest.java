package com.ringivo.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentRequest(
        UUID patientId,
        @Size(max = 140) String patientName,
        @Size(max = 30) String patientMobile,
        @Size(max = 180) String patientEmail,
        @Size(max = 2000) String patientNotes,
        @NotNull @FutureOrPresent OffsetDateTime startAt,
        @Min(5) @Max(240) Integer durationMinutes,
        @Size(max = 300) String reason,
        @Size(max = 2000) String notes,
        @Size(max = 80) String source
) {
}
