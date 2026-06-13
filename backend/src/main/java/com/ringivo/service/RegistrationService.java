package com.ringivo.service;

import com.ringivo.config.ClinicDefaultsProperties;
import com.ringivo.dto.RegisterRequest;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.Role;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.entity.UserAccount;
import com.ringivo.exception.BadRequestException;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.repository.ClinicSettingsRepository;
import com.ringivo.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {
    private final ClinicRepository clinicRepository;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final UserAccountRepository userAccountRepository;
    private final SubscriptionService subscriptionService;
    private final ClinicDefaultsProperties defaults;
    private final PasswordEncoder passwordEncoder;

    /**
     * Register a new clinic with admin user and trial period
     * Performs the following:
     * 1. Validate email uniqueness
     * 2. Create Clinic with TRIAL plan and ACTIVE status
     * 3. Start 7-day trial
     * 4. Create ClinicSettings with defaults
     * 5. Create admin user (CLINIC_ADMIN role)
     * 6. Return created clinic
     */
    @Transactional
    public Clinic registerClinic(RegisterRequest request) {
        // Validate email uniqueness
        if (userAccountRepository.findByEmailIgnoreCase(request.email()).isPresent()) {
            throw new BadRequestException("Email already registered");
        }

        // 1. Create clinic
        Clinic clinic = new Clinic();
        clinic.setName(request.clinicName());
        clinic.setAddress(request.address());
        clinic.setTimezone(request.timezone());
        clinic.setPhone(request.phone());
        clinic.setWhatsappNumber(request.whatsappNumber());
        clinic.setEmail(request.email());
        clinic.setOwnerName(request.ownerName());
        clinic.setSpecialization(request.specialization());
        clinic.setNumberOfDoctors(request.numberOfDoctors() != null ? Integer.valueOf(request.numberOfDoctors()) : null);
        clinic.setActive(true);
        clinic.setSubscriptionPlan(SubscriptionPlan.TRIAL);
        clinic.setStatus(ClinicStatus.ACTIVE);

        Clinic saved = clinicRepository.save(clinic);
        log.info("Clinic created: {} (ID: {})", saved.getName(), saved.getId());

        // 2. Initialize trial (7 days)
        subscriptionService.startTrial(saved);
        log.info("Trial started for clinic: {}", saved.getId());

        // 3. Create clinic settings with defaults
        ClinicSettings settings = new ClinicSettings();
        settings.setClinic(saved);
        settings.setWorkingHoursStart(defaults.workingHoursStart());
        settings.setWorkingHoursEnd(defaults.workingHoursEnd());
        settings.setSlotDurationMinutes(defaults.slotDurationMinutes());
        settings.setDailyAppointmentLimit(defaults.dailyAppointmentLimit());
        settings.setConcurrentAppointmentLimit(defaults.concurrentAppointmentLimit());
        settings.setGoogleReviewLink(defaults.googleReviewLink());
        clinicSettingsRepository.save(settings);
        log.info("Clinic settings initialized for clinic: {}", saved.getId());

        // 4. Create admin user
        UserAccount admin = new UserAccount();
        admin.setClinic(saved);
        admin.setName(request.ownerName());
        admin.setEmail(request.email());
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(Role.CLINIC_ADMIN);
        admin.setActive(true);
        userAccountRepository.save(admin);
        log.info("Admin user created: {} for clinic: {}", request.email(), saved.getId());

        // 5. Send welcome email (optional - don't fail registration if email fails)
        try {
            log.info("Sending welcome email to: {}", request.email());
            // emailService.sendWelcomeEmail(request.email(), request.ownerName(), saved.getName());
            // Email service not yet implemented - placeholder
        } catch (Exception e) {
            log.warn("Failed to send welcome email to: {}", request.email(), e);
            // Don't fail registration if email fails
        }

        log.info("Registration completed successfully for clinic: {}", saved.getId());
        return saved;
    }
}
