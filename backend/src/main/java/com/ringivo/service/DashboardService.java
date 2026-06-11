package com.ringivo.service;

import com.ringivo.dto.DashboardResponse;
import com.ringivo.entity.AppointmentStatus;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.MissedCallStatus;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.MissedCallRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final TenantService tenantService;
    private final AppointmentService appointmentService;
    private final AppointmentRepository appointmentRepository;
    private final MissedCallRepository missedCallRepository;

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        Clinic clinic = tenantService.currentClinic();
        ZoneId zone = ZoneId.of(clinic.getTimezone());
        LocalDate today = LocalDate.now(zone);
        OffsetDateTime from = today.atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime to = today.plusDays(1).atStartOfDay(zone).toOffsetDateTime();
        OffsetDateTime now = OffsetDateTime.now(zone);

        return new DashboardResponse(
                appointmentRepository.countByClinicIdAndStartAtBetween(clinic.getId(), from, to),
                appointmentService.upcoming(clinic.getId(), now),
                missedCallRepository.countByClinicIdAndReceivedAtBetween(clinic.getId(), from, to),
                missedCallRepository.countByClinicIdAndRecoveredTrue(clinic.getId()),
                missedCallRepository.countByClinicIdAndStatus(clinic.getId(), MissedCallStatus.BOOKING_PENDING)
                        + appointmentRepository.countByClinicIdAndStatus(clinic.getId(), AppointmentStatus.BOOKED)
        );
    }
}
