package com.ringivo.scheduler;

import com.ringivo.config.GoogleCalendarProperties;
import com.ringivo.config.MessageProperties;
import com.ringivo.entity.Appointment;
import com.ringivo.integration.WhatsappProvider;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ClinicSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewRequestScheduler {
    private final AppointmentRepository appointmentRepository;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final WhatsappProvider whatsappProvider;
    private final MessageProperties messageProperties;
    private final GoogleCalendarProperties googleCalendarProperties;

    @Scheduled(cron = "${ringivo.scheduler.review-request-cron}")
    @Transactional
    public void sendReviewRequests() {
        for (Appointment appointment : appointmentRepository.findCompletedAppointmentsNeedingReview(OffsetDateTime.now())) {
            String reviewLink = clinicSettingsRepository.findByClinicId(appointment.getClinic().getId())
                    .map(settings -> settings.getGoogleReviewLink())
                    .orElse(googleCalendarProperties.reviewLink());
            whatsappProvider.sendText(
                    appointment.getClinic(),
                    appointment.getPatient().getMobile(),
                    messageProperties.reviewRequestText() + " " + reviewLink
            );
            appointment.setReviewRequested(true);
            log.info("Review request sent for appointment {}", appointment.getId());
        }
    }
}
