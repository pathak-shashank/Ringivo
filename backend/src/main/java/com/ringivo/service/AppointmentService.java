package com.ringivo.service;

import com.ringivo.dto.AppointmentRequest;
import com.ringivo.dto.AppointmentResponse;
import com.ringivo.dto.AppointmentUpdateRequest;
import com.ringivo.dto.PageResponse;
import com.ringivo.dto.RescheduleAppointmentRequest;
import com.ringivo.entity.Appointment;
import com.ringivo.entity.AppointmentStatus;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import com.ringivo.entity.DoctorAwayTime;
import com.ringivo.entity.Patient;
import com.ringivo.exception.BadRequestException;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.integration.GoogleCalendarClient;
import com.ringivo.mapper.AppointmentMapper;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ClinicSettingsRepository;
import com.ringivo.repository.DoctorAwayTimeRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final TenantService tenantService;
    private final PatientService patientService;
    private final AppointmentRepository appointmentRepository;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final DoctorAwayTimeRepository doctorAwayTimeRepository;
    private final AppointmentMapper appointmentMapper;
    private final GoogleCalendarClient googleCalendarClient;
    private final ConversationService conversationService;

    @Transactional
    public AppointmentResponse create(AppointmentRequest request) {
        Clinic clinic = tenantService.currentClinic();
        ClinicSettings settings = settings(clinic.getId());
        Patient patient = patientService.findOrCreateForAppointment(
                clinic,
                request.patientId(),
                request.patientName(),
                request.patientMobile(),
                request.patientEmail(),
                request.patientNotes()
        );
        int duration = request.durationMinutes() == null ? settings.getSlotDurationMinutes() : request.durationMinutes();
        OffsetDateTime endAt = request.startAt().plusMinutes(duration);
        validateSlot(clinic, settings, request.startAt(), endAt, null);

        Appointment appointment = new Appointment();
        appointment.setClinic(clinic);
        appointment.setPatient(patient);
        appointment.setStartAt(request.startAt());
        appointment.setEndAt(endAt);
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setReason(request.reason());
        appointment.setNotes(request.notes());
        appointment.setReminderSent(false);
        appointment.setReviewRequested(false);
        Appointment saved = appointmentRepository.save(appointment);
        saved.setGoogleEventId(googleCalendarClient.createEvent(saved));
        if ("booking_simulator".equalsIgnoreCase(request.source())) {
            conversationService.recordSimulatorBooking(saved);
        } else {
            conversationService.recordAppointmentCreated(saved);
        }
        return appointmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> search(LocalDate date, String patient, AppointmentStatus status, Pageable pageable) {
        UUID clinicId = tenantService.currentClinicId();
        Clinic clinic = tenantService.currentClinic();
        Specification<Appointment> spec = (root, cq, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("clinic").get("id"), clinicId));
            if (date != null) {
                ZoneId zone = ZoneId.of(clinic.getTimezone());
                predicates.add(cb.greaterThanOrEqualTo(root.get("startAt"), date.atStartOfDay(zone).toOffsetDateTime()));
                predicates.add(cb.lessThan(root.get("startAt"), date.plusDays(1).atStartOfDay(zone).toOffsetDateTime()));
            }
            if (StringUtils.hasText(patient)) {
                String like = "%" + patient.toLowerCase() + "%";
                UUID patientId = parseUuid(patient);
                predicates.add(cb.or(
                        patientId == null ? cb.disjunction() : cb.equal(root.get("patient").get("id"), patientId),
                        cb.like(cb.lower(root.get("patient").get("name")), like),
                        cb.like(cb.lower(root.get("patient").get("mobile")), like)
                ));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return PageResponse.from(appointmentRepository.findAll(spec, pageable).map(appointmentMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public AppointmentResponse get(UUID id) {
        return appointmentMapper.toResponse(getEntity(id));
    }

    @Transactional
    public AppointmentResponse update(UUID id, AppointmentUpdateRequest request) {
        Appointment appointment = getEntity(id);
        OffsetDateTime previousStartAt = appointment.getStartAt();
        AppointmentStatus previousStatus = appointment.getStatus();
        ClinicSettings settings = settings(appointment.getClinic().getId());
        OffsetDateTime startAt = request.startAt() == null ? appointment.getStartAt() : request.startAt();
        int duration = request.durationMinutes() == null
                ? (int) java.time.Duration.between(appointment.getStartAt(), appointment.getEndAt()).toMinutes()
                : request.durationMinutes();
        OffsetDateTime endAt = startAt.plusMinutes(duration);
        validateSlot(appointment.getClinic(), settings, startAt, endAt, appointment.getId());

        appointment.setStartAt(startAt);
        appointment.setEndAt(endAt);
        if (request.status() != null) {
            appointment.setStatus(request.status());
        }
        if (request.reason() != null) {
            appointment.setReason(request.reason());
        }
        if (request.notes() != null) {
            appointment.setNotes(request.notes());
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            googleCalendarClient.deleteEvent(appointment.getGoogleEventId());
            appointment.setGoogleEventId(null);
        } else {
            googleCalendarClient.updateEvent(appointment);
        }
        if (!previousStartAt.equals(appointment.getStartAt())) {
            conversationService.recordAppointmentRescheduled(appointment);
        } else if (previousStatus != appointment.getStatus()) {
            conversationService.recordAppointmentStatusChanged(appointment, previousStatus);
        }
        return appointmentMapper.toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse reschedule(UUID id, RescheduleAppointmentRequest request) {
        Appointment appointment = getEntity(id);
        int duration = request.durationMinutes() == null
                ? (int) java.time.Duration.between(appointment.getStartAt(), appointment.getEndAt()).toMinutes()
                : request.durationMinutes();
        return update(id, new AppointmentUpdateRequest(request.startAt(), duration, appointment.getStatus(), null, null));
    }

    @Transactional
    public AppointmentResponse cancel(UUID id) {
        Appointment appointment = getEntity(id);
        AppointmentStatus previousStatus = appointment.getStatus();
        appointment.setStatus(AppointmentStatus.CANCELLED);
        googleCalendarClient.deleteEvent(appointment.getGoogleEventId());
        appointment.setGoogleEventId(null);
        conversationService.recordAppointmentStatusChanged(appointment, previousStatus);
        return appointmentMapper.toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> upcoming(UUID clinicId, OffsetDateTime now) {
        return appointmentRepository.findTop10ByClinicIdAndStartAtAfterAndStatusInOrderByStartAtAsc(
                        clinicId,
                        now,
                        List.of(AppointmentStatus.BOOKED, AppointmentStatus.CONFIRMED))
                .stream()
                .map(appointmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LocalTime> getAvailableSlots(LocalDate date) {
        Clinic clinic = tenantService.currentClinic();
        ClinicSettings settings = settings(clinic.getId());
        ZoneId zone = ZoneId.of(clinic.getTimezone());

        LocalTime workingStart = LocalTime.parse(settings.getWorkingHoursStart());
        LocalTime workingEnd = LocalTime.parse(settings.getWorkingHoursEnd());
        int duration = settings.getSlotDurationMinutes();

        OffsetDateTime dayStart = date.atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime dayEnd = date.plusDays(1).atStartOfDay(zone).toOffsetDateTime();

        List<Appointment> dailyAppointments = appointmentRepository.findAllByClinicIdAndStartAtBetweenOrderByStartAtAsc(clinic.getId(), dayStart, dayEnd);
        List<DoctorAwayTime> dailyAwayTimes = doctorAwayTimeRepository.findOverlapping(clinic.getId(), dayStart, dayEnd);

        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime current = workingStart;
        while (current.plusMinutes(duration).isBefore(workingEnd) || current.plusMinutes(duration).equals(workingEnd)) {
            OffsetDateTime slotStart = date.atTime(current).atZone(zone).toOffsetDateTime();
            OffsetDateTime slotEnd = slotStart.plusMinutes(duration);

            // Check if doctor is away
            boolean isAway = dailyAwayTimes.stream().anyMatch(away ->
                    slotStart.isBefore(away.getEndAt()) && slotEnd.isAfter(away.getStartAt()));

            if (!isAway) {
                // Check concurrent limit
                long overlapping = dailyAppointments.stream().filter(app ->
                        app.getStatus() != AppointmentStatus.CANCELLED &&
                                slotStart.isBefore(app.getEndAt()) && slotEnd.isAfter(app.getStartAt())).count();

                if (overlapping < settings.getConcurrentAppointmentLimit()) {
                    availableSlots.add(current);
                }
            }

            current = current.plusMinutes(duration);
        }

        return availableSlots;
    }

    Appointment getEntity(UUID id) {
        return appointmentRepository.findByIdAndClinicId(id, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    private ClinicSettings settings(UUID clinicId) {
        return clinicSettingsRepository.findByClinicId(clinicId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic settings not found"));
    }

    private UUID parseUuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private void validateSlot(Clinic clinic, ClinicSettings settings, OffsetDateTime startAt, OffsetDateTime endAt, UUID appointmentId) {
        ZoneId zone = ZoneId.of(clinic.getTimezone());
        LocalTime localStart = startAt.atZoneSameInstant(zone).toLocalTime();
        LocalTime localEnd = endAt.atZoneSameInstant(zone).toLocalTime();
        LocalTime workingStart = LocalTime.parse(settings.getWorkingHoursStart());
        LocalTime workingEnd = LocalTime.parse(settings.getWorkingHoursEnd());
        if (localStart.isBefore(workingStart) || localEnd.isAfter(workingEnd)) {
            throw new BadRequestException("Appointment is outside clinic working hours (" + workingStart + " - " + workingEnd + ")");
        }

        List<DoctorAwayTime> awayTimes = doctorAwayTimeRepository.findOverlapping(clinic.getId(), startAt, endAt);
        if (!awayTimes.isEmpty()) {
            throw new BadRequestException("Doctor is away/off during this time: " + awayTimes.get(0).getReason());
        }

        LocalDate localDate = startAt.atZoneSameInstant(zone).toLocalDate();
        OffsetDateTime dayStart = localDate.atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime dayEnd = localDate.plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        long dailyCount = appointmentRepository.countActiveAppointmentsBetween(clinic.getId(), dayStart, dayEnd);
        if (appointmentId == null && dailyCount >= settings.getDailyAppointmentLimit()) {
            throw new BadRequestException("Daily appointment limit reached (" + settings.getDailyAppointmentLimit() + ")");
        }

        long overlapping = appointmentId == null
                ? appointmentRepository.countOverlappingAppointments(clinic.getId(), startAt, endAt)
                : appointmentRepository.countOverlappingAppointmentsExcluding(clinic.getId(), appointmentId, startAt, endAt);
        if (overlapping >= settings.getConcurrentAppointmentLimit()) {
            throw new BadRequestException("Concurrent appointment limit reached (" + settings.getConcurrentAppointmentLimit() + ")");
        }
    }
}
