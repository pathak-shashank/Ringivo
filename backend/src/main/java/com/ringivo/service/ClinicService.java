package com.ringivo.service;

import com.ringivo.dto.ClinicRequest;
import com.ringivo.dto.ClinicResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.mapper.ClinicMapper;
import com.ringivo.config.ClinicDefaultsProperties;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.repository.ClinicSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClinicService {
    private final ClinicRepository clinicRepository;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final ClinicMapper clinicMapper;
    private final ClinicDefaultsProperties defaults;

    @Transactional
    public ClinicResponse create(ClinicRequest request) {
        Clinic clinic = new Clinic();
        apply(request, clinic);
        Clinic saved = clinicRepository.save(clinic);

        ClinicSettings settings = new ClinicSettings();
        settings.setClinic(saved);
        settings.setWorkingHoursStart(defaults.workingHoursStart());
        settings.setWorkingHoursEnd(defaults.workingHoursEnd());
        settings.setSlotDurationMinutes(defaults.slotDurationMinutes());
        settings.setDailyAppointmentLimit(defaults.dailyAppointmentLimit());
        settings.setConcurrentAppointmentLimit(defaults.concurrentAppointmentLimit());
        settings.setGoogleReviewLink(defaults.googleReviewLink());
        clinicSettingsRepository.save(settings);
        return clinicMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClinicResponse> list(Pageable pageable) {
        return PageResponse.from(clinicRepository.findAll(pageable).map(clinicMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ClinicResponse> listByStatus(com.ringivo.entity.ClinicStatus status, Pageable pageable) {
        return PageResponse.from(clinicRepository.findByStatus(status, pageable).map(clinicMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ClinicResponse> listByPlan(com.ringivo.entity.SubscriptionPlan plan, Pageable pageable) {
        return PageResponse.from(clinicRepository.findBySubscriptionPlan(plan, pageable).map(clinicMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ClinicResponse> listByStatusAndPlan(com.ringivo.entity.ClinicStatus status, com.ringivo.entity.SubscriptionPlan plan, Pageable pageable) {
        return PageResponse.from(clinicRepository.findByStatusAndSubscriptionPlan(status, plan, pageable).map(clinicMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ClinicResponse get(UUID id) {
        return clinicMapper.toResponse(entity(id));
    }

    @Transactional
    public ClinicResponse update(UUID id, ClinicRequest request) {
        Clinic clinic = entity(id);
        apply(request, clinic);
        return clinicMapper.toResponse(clinic);
    }

    @Transactional
    public void delete(UUID id) {
        Clinic clinic = entity(id);
        clinic.setActive(false);
    }

    private Clinic entity(UUID id) {
        return clinicRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));
    }

    private void apply(ClinicRequest request, Clinic clinic) {
        clinic.setName(request.name());
        clinic.setPhone(request.phone());
        clinic.setWhatsappNumber(request.whatsappNumber());
        clinic.setEmail(request.email());
        clinic.setOwnerName(request.ownerName());
        clinic.setSpecialization(request.specialization());
        clinic.setNumberOfDoctors(request.numberOfDoctors());
        clinic.setAddress(request.address());
        clinic.setTimezone(request.timezone());
        clinic.setActive(request.active());
    }
}
