package com.ringivo.dto;

import com.ringivo.entity.AppointmentStatus;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID patientId,
        String patientName,
        String patientMobile,
        OffsetDateTime startAt,
        OffsetDateTime endAt,
        AppointmentStatus status,
        String reason,
        String notes,
        String googleEventId,
        boolean reminderSent,
        boolean reviewRequested,
        Instant createdAt,
        Instant updatedAt
) {
}
