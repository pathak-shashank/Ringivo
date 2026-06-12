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
import com.ringivo.entity.Patient;
import com.ringivo.exception.BadRequestException;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.integration.GoogleCalendarClient;
import com.ringivo.mapper.AppointmentMapper;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ClinicSettingsRepository;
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
    private final AppointmentMapper appointmentMapper;
    private final GoogleCalendarClient googleCalendarClient;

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
                predicates.add(cb.or(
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
        appointment.setStatus(AppointmentStatus.CANCELLED);
        googleCalendarClient.deleteEvent(appointment.getGoogleEventId());
        appointment.setGoogleEventId(null);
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

    Appointment getEntity(UUID id) {
        return appointmentRepository.findByIdAndClinicId(id, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    private ClinicSettings settings(UUID clinicId) {
        return clinicSettingsRepository.findByClinicId(clinicId)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic settings not found"));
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
