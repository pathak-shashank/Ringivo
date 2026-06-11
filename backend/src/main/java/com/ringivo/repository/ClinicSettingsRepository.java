package com.ringivo.repository;

import com.ringivo.entity.ClinicSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClinicSettingsRepository extends JpaRepository<ClinicSettings, UUID> {
    Optional<ClinicSettings> findByClinicId(UUID clinicId);
}
