package com.ringivo.dto;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record DoctorAwayTimeRequest(
    @NotNull OffsetDateTime startAt,
    @NotNull OffsetDateTime endAt,
    String reason
) {}
