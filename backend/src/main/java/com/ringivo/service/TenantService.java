package com.ringivo.service;

import com.ringivo.entity.Clinic;
import com.ringivo.entity.Role;
import com.ringivo.exception.BadRequestException;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.util.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {
    private final ClinicRepository clinicRepository;

    public UUID currentClinicId() {
        UUID clinicId = TenantContext.clinicId();
        if (clinicId == null && TenantContext.role() != Role.SUPER_ADMIN) {
            throw new BadRequestException("Authenticated user is not associated with a clinic");
        }
        return clinicId;
    }

    public Clinic currentClinic() {
        UUID clinicId = currentClinicId();
        if (clinicId == null) {
            throw new BadRequestException("SUPER_ADMIN requests must specify a clinic-scoped operation");
        }
        return clinicRepository.findById(clinicId)
                .filter(Clinic::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));
    }

    public Clinic clinic(UUID clinicId) {
        return clinicRepository.findById(clinicId)
                .filter(Clinic::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found"));
    }
}
