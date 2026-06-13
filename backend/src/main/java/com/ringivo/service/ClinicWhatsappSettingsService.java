package com.ringivo.service;

import com.ringivo.config.WhatsappProperties;
import com.ringivo.dto.ClinicWhatsappSettingsRequest;
import com.ringivo.dto.ClinicWhatsappSettingsResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicWhatsappSettings;
import com.ringivo.entity.WhatsappConnectionStatus;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.repository.ClinicWhatsappSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClinicWhatsappSettingsService {
    private final TenantService tenantService;
    private final ClinicRepository clinicRepository;
    private final ClinicWhatsappSettingsRepository repository;
    private final WhatsappProperties whatsappProperties;
    private final SecretCryptoService secretCryptoService;

    @Transactional(readOnly = true)
    public ClinicWhatsappSettingsResponse getCurrentClinicSettings() {
        Clinic clinic = tenantService.currentClinic();
        return repository.findByClinicId(clinic.getId())
                .map(this::toResponse)
                .orElseGet(() -> emptyResponse(clinic));
    }

    @Transactional
    public ClinicWhatsappSettingsResponse updateCurrentClinicSettings(ClinicWhatsappSettingsRequest request) {
        Clinic clinic = tenantService.currentClinic();
        ClinicWhatsappSettings settings = repository.findByClinicId(clinic.getId())
                .orElseGet(() -> {
                    ClinicWhatsappSettings created = new ClinicWhatsappSettings();
                    created.setClinic(clinic);
                    created.setPhoneNumber(clinic.getWhatsappNumber());
                    created.setStatus(WhatsappConnectionStatus.NOT_CONNECTED);
                    return created;
                });

        if (StringUtils.hasText(request.phoneNumber())) {
            settings.setPhoneNumber(request.phoneNumber());
        }
        if (request.phoneNumberId() != null) {
            settings.setPhoneNumberId(blankToNull(request.phoneNumberId()));
        }
        if (request.businessAccountId() != null) {
            settings.setBusinessAccountId(blankToNull(request.businessAccountId()));
        }
        if (StringUtils.hasText(request.accessToken())) {
            settings.setAccessToken(secretCryptoService.encrypt(request.accessToken()));
        }
        if (request.status() != null) {
            settings.setStatus(request.status());
        }
        if (request.enabled() != null) {
            settings.setEnabled(request.enabled());
            if (request.enabled() && settings.getStatus() == WhatsappConnectionStatus.NOT_CONNECTED) {
                settings.setStatus(WhatsappConnectionStatus.PENDING);
            }
        }

        return toResponse(repository.save(settings));
    }

    @Transactional(readOnly = true)
    public Optional<ClinicWhatsappSettings> findEnabledByClinic(Clinic clinic) {
        return repository.findByClinicId(clinic.getId())
                .filter(ClinicWhatsappSettings::isEnabled)
                .filter(settings -> StringUtils.hasText(settings.getPhoneNumberId()))
                .filter(settings -> StringUtils.hasText(settings.getAccessToken()));
    }

    @Transactional(readOnly = true)
    public Optional<Clinic> findClinicByPhoneNumberId(String phoneNumberId) {
        if (!StringUtils.hasText(phoneNumberId)) {
            return Optional.empty();
        }
        return repository.findByPhoneNumberIdAndEnabledTrue(phoneNumberId)
                .map(ClinicWhatsappSettings::getClinic);
    }

    @Transactional(readOnly = true)
    public Optional<Clinic> findClinicByWhatsappNumber(String number) {
        if (!StringUtils.hasText(number)) {
            return Optional.empty();
        }
        Optional<Clinic> fromSettings = repository.findByPhoneNumberAndEnabledTrue(number)
                .map(ClinicWhatsappSettings::getClinic);
        if (fromSettings.isPresent()) {
            return fromSettings;
        }
        return clinicRepository.findByWhatsappNumber(number);
    }

    private ClinicWhatsappSettingsResponse emptyResponse(Clinic clinic) {
        return new ClinicWhatsappSettingsResponse(
                null,
                clinic.getId(),
                clinic.getWhatsappNumber(),
                null,
                null,
                false,
                WhatsappConnectionStatus.NOT_CONNECTED,
                false,
                whatsappProperties.enabled(),
                null
        );
    }

    private ClinicWhatsappSettingsResponse toResponse(ClinicWhatsappSettings settings) {
        return new ClinicWhatsappSettingsResponse(
                settings.getId(),
                settings.getClinic().getId(),
                settings.getPhoneNumber(),
                settings.getPhoneNumberId(),
                settings.getBusinessAccountId(),
                StringUtils.hasText(settings.getAccessToken()),
                settings.getStatus(),
                settings.isEnabled(),
                !settings.isEnabled() && whatsappProperties.enabled(),
                settings.getUpdatedAt()
        );
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
