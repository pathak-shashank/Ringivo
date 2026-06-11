package com.ringivo.dto;

import java.util.UUID;

public record ClinicSettingsResponse(
        UUID id,
        UUID clinicId,
        String workingHoursStart,
        String workingHoursEnd,
        int slotDurationMinutes,
        int dailyAppointmentLimit,
        int concurrentAppointmentLimit,
        String googleReviewLink
) {
}
