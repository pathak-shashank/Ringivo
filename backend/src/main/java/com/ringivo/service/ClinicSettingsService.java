package com.ringivo.service;

import com.ringivo.dto.ClinicResponse;
import com.ringivo.dto.ClinicSettingsRequest;
import com.ringivo.dto.ClinicSettingsResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.mapper.ClinicMapper;
import com.ringivo.repository.ClinicSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClinicSettingsService {
    private final TenantService tenantService;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final ClinicMapper clinicMapper;

    @Transactional(readOnly = true)
    public ClinicResponse currentClinic() {
        return clinicMapper.toResponse(tenantService.currentClinic());
    }

    @Transactional(readOnly = true)
    public ClinicSettingsResponse getSettings() {
        Clinic clinic = tenantService.currentClinic();
        return clinicSettingsRepository.findByClinicId(clinic.getId())
                .map(clinicMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic settings not found"));
    }

    @Transactional
    public ClinicSettingsResponse updateSettings(ClinicSettingsRequest request) {
        Clinic clinic = tenantService.currentClinic();
        ClinicSettings settings = clinicSettingsRepository.findByClinicId(clinic.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Clinic settings not found"));
        settings.setWorkingHoursStart(request.workingHoursStart());
        settings.setWorkingHoursEnd(request.workingHoursEnd());
        settings.setSlotDurationMinutes(request.slotDurationMinutes());
        settings.setDailyAppointmentLimit(request.dailyAppointmentLimit());
        settings.setConcurrentAppointmentLimit(request.concurrentAppointmentLimit());
        settings.setGoogleReviewLink(request.googleReviewLink());
        return clinicMapper.toResponse(settings);
    }
}
