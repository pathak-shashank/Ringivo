package com.ringivo.scheduler;

import com.ringivo.config.MessageProperties;
import com.ringivo.entity.Appointment;
import com.ringivo.entity.AppointmentStatus;
import com.ringivo.entity.Clinic;
import com.ringivo.integration.WhatsappProvider;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ClinicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentReminderScheduler {
    private final ClinicRepository clinicRepository;
    private final AppointmentRepository appointmentRepository;
    private final WhatsappProvider whatsappProvider;
    private final MessageProperties messageProperties;

    @Scheduled(cron = "${ringivo.scheduler.appointment-reminder-cron}")
    @Transactional
    public void sendAppointmentReminders() {
        for (Clinic clinic : clinicRepository.findByActiveTrue()) {
            ZoneId zone = ZoneId.of(clinic.getTimezone());
            OffsetDateTime from = OffsetDateTime.now(zone).plusHours(23);
            OffsetDateTime to = OffsetDateTime.now(zone).plusHours(25);
            List<Appointment> appointments = appointmentRepository.findAppointmentsForReminder(
                    clinic.getId(),
                    from,
                    to,
                    List.of(AppointmentStatus.BOOKED, AppointmentStatus.CONFIRMED)
            );
            for (Appointment appointment : appointments) {
                whatsappProvider.sendTemplate(
                        clinic,
                        appointment.getPatient().getMobile(),
                        messageProperties.reminderTemplate(),
                        Map.of(
                                "patientName", appointment.getPatient().getName(),
                                "clinicName", clinic.getName(),
                                "appointmentTime", appointment.getStartAt().toString()
                        )
                );
                appointment.setReminderSent(true);
                log.info("Appointment reminder sent for appointment {}", appointment.getId());
            }
        }
    }
}
