package com.ringivo.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ClinicExpiringTrialsResponse(
    UUID clinicId,
    String clinicName,
    LocalDate trialEndDate,
    int daysRemaining
) {}

