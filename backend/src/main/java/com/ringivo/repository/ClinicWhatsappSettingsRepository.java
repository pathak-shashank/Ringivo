package com.ringivo.repository;

import com.ringivo.entity.ClinicWhatsappSettings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClinicWhatsappSettingsRepository extends JpaRepository<ClinicWhatsappSettings, UUID> {
    Optional<ClinicWhatsappSettings> findByClinicId(UUID clinicId);

    Optional<ClinicWhatsappSettings> findByPhoneNumberIdAndEnabledTrue(String phoneNumberId);

    Optional<ClinicWhatsappSettings> findByPhoneNumberAndEnabledTrue(String phoneNumber);
}
