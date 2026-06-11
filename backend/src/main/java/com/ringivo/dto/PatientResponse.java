package com.ringivo.dto;

import java.time.Instant;
import java.util.UUID;

public record PatientResponse(
        UUID id,
        String name,
        String mobile,
        String email,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
