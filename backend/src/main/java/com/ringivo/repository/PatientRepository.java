package com.ringivo.repository;

import com.ringivo.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID>, JpaSpecificationExecutor<Patient> {
    Optional<Patient> findByIdAndClinicId(UUID id, UUID clinicId);

    Optional<Patient> findByClinicIdAndMobile(UUID clinicId, String mobile);

    Page<Patient> findByClinicId(UUID clinicId, Pageable pageable);
}
