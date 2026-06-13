package com.ringivo.service;

import com.ringivo.dto.PageResponse;
import com.ringivo.dto.PatientRequest;
import com.ringivo.dto.PatientResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.Patient;
import com.ringivo.exception.BadRequestException;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.mapper.PatientMapper;
import com.ringivo.repository.PatientRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final TenantService tenantService;
    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @Transactional
    public PatientResponse create(PatientRequest request) {
        Clinic clinic = tenantService.currentClinic();
        patientRepository.findByClinicIdAndMobile(clinic.getId(), request.mobile())
                .ifPresent(patient -> {
                    throw new BadRequestException("Patient with this mobile already exists");
                });
        Patient patient = new Patient();
        patient.setClinic(clinic);
        apply(request, patient);
        return patientMapper.toResponse(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public PageResponse<PatientResponse> search(String query, Pageable pageable) {
        UUID clinicId = tenantService.currentClinicId();
        Specification<Patient> spec = (root, cq, cb) -> {
            ArrayList<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("clinic").get("id"), clinicId));
            if (StringUtils.hasText(query)) {
                String like = "%" + query.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), like),
                        cb.like(cb.lower(root.get("mobile")), like),
                        cb.like(cb.lower(root.get("email")), like)
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return PageResponse.from(patientRepository.findAll(spec, pageable).map(patientMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PatientResponse get(UUID id) {
        return patientMapper.toResponse(getEntity(id));
    }

    @Transactional
    public PatientResponse update(UUID id, PatientRequest request) {
        Patient patient = getEntity(id);
        patientRepository.findByClinicIdAndMobile(patient.getClinic().getId(), request.mobile())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Patient with this mobile already exists");
                });
        apply(request, patient);
        return patientMapper.toResponse(patient);
    }

    @Transactional
    public void delete(UUID id) {
        patientRepository.delete(getEntity(id));
    }

    Patient getEntity(UUID id) {
        return patientRepository.findByIdAndClinicId(id, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    }

    Patient getEntityForClinic(UUID id, UUID clinicId) {
        return patientRepository.findByIdAndClinicId(id, clinicId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    }

    Patient findOrCreateForAppointment(Clinic clinic, UUID patientId, String name, String mobile, String email, String notes) {
        if (patientId != null) {
            return patientRepository.findByIdAndClinicId(patientId, clinic.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        }
        if (!StringUtils.hasText(name) || !StringUtils.hasText(mobile)) {
            throw new BadRequestException("Either patientId or patient name and mobile are required");
        }
        return patientRepository.findByClinicIdAndMobile(clinic.getId(), mobile)
                .orElseGet(() -> {
                    Patient patient = new Patient();
                    patient.setClinic(clinic);
                    patient.setName(name);
                    patient.setMobile(mobile);
                    patient.setEmail(email);
                    patient.setNotes(notes);
                    return patientRepository.save(patient);
                });
    }

    Patient findOrCreateForCommunication(Clinic clinic, String name, String mobile) {
        if (!StringUtils.hasText(mobile)) {
            throw new BadRequestException("Patient mobile is required");
        }
        return patientRepository.findByClinicIdAndMobile(clinic.getId(), mobile)
                .orElseGet(() -> {
                    Patient patient = new Patient();
                    patient.setClinic(clinic);
                    patient.setName(StringUtils.hasText(name) ? name : mobile);
                    patient.setMobile(mobile);
                    return patientRepository.save(patient);
                });
    }

    private void apply(PatientRequest request, Patient patient) {
        patient.setName(request.name());
        patient.setMobile(request.mobile());
        patient.setEmail(request.email());
        patient.setNotes(request.notes());
    }
}
