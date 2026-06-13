package com.ringivo.service;

import com.ringivo.dto.DoctorAwayTimeRequest;
import com.ringivo.dto.DoctorAwayTimeResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.DoctorAwayTime;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.mapper.DoctorAwayTimeMapper;
import com.ringivo.repository.DoctorAwayTimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorAwayTimeService {
    private final TenantService tenantService;
    private final DoctorAwayTimeRepository doctorAwayTimeRepository;
    private final DoctorAwayTimeMapper doctorAwayTimeMapper;

    @Transactional(readOnly = true)
    public List<DoctorAwayTimeResponse> getAll() {
        return doctorAwayTimeRepository.findAllByClinicIdOrderByStartAtDesc(tenantService.currentClinicId())
                .stream()
                .map(doctorAwayTimeMapper::toResponse)
                .toList();
    }

    @Transactional
    public DoctorAwayTimeResponse create(DoctorAwayTimeRequest request) {
        Clinic clinic = tenantService.currentClinic();
        DoctorAwayTime entity = new DoctorAwayTime();
        entity.setClinic(clinic);
        entity.setStartAt(request.startAt());
        entity.setEndAt(request.endAt());
        entity.setReason(request.reason());
        return doctorAwayTimeMapper.toResponse(doctorAwayTimeRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        DoctorAwayTime entity = doctorAwayTimeRepository.findByIdAndClinicId(id, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor away time not found"));
        doctorAwayTimeRepository.delete(entity);
    }
}
