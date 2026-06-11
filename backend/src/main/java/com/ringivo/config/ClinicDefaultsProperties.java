package com.ringivo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ringivo.clinic-defaults")
public record ClinicDefaultsProperties(
        String workingHoursStart,
        String workingHoursEnd,
        int slotDurationMinutes,
        int dailyAppointmentLimit,
        int concurrentAppointmentLimit,
        String googleReviewLink
) {
}
