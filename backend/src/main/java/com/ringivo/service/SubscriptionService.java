package com.ringivo.service;

import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.exception.BadRequestException;
import com.ringivo.repository.ClinicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {
    private final ClinicRepository clinicRepository;

    private static final int TRIAL_DAYS = 7;

    /**
     * Start a 7-day trial for a new clinic
     */
    @Transactional
    public void startTrial(Clinic clinic) {
        if (clinic.getSubscriptionPlan() != SubscriptionPlan.TRIAL) {
            throw new BadRequestException("Clinic is not on trial plan");
        }

        LocalDate now = LocalDate.now();
        clinic.setStatus(ClinicStatus.ACTIVE);
        clinic.setTrialStartDate(now);
        clinic.setTrialEndDate(now.plusDays(TRIAL_DAYS));
        clinicRepository.save(clinic);
    }

    /**
     * Upgrade clinic from trial to paid plan
     */
    @Transactional
    public void upgrade(UUID clinicId, SubscriptionPlan plan, int planDurationDays) {
        if (plan == SubscriptionPlan.TRIAL) {
            throw new BadRequestException("Cannot upgrade to TRIAL plan");
        }

        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        LocalDate now = LocalDate.now();
        clinic.setSubscriptionPlan(plan);
        clinic.setStatus(ClinicStatus.ACTIVE);
        clinic.setSubscriptionStartDate(now);
        clinic.setSubscriptionEndDate(now.plusDays(planDurationDays));
        clinic.setTrialStartDate(null);
        clinic.setTrialEndDate(null);
        clinicRepository.save(clinic);
    }

    /**
     * Renew clinic subscription
     */
    @Transactional
    public void renew(UUID clinicId, int planDurationDays) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        if (clinic.getSubscriptionPlan() == SubscriptionPlan.TRIAL) {
            throw new BadRequestException("Cannot renew trial plan");
        }

        LocalDate now = LocalDate.now();
        clinic.setSubscriptionStartDate(now);
        clinic.setSubscriptionEndDate(now.plusDays(planDurationDays));
        clinic.setStatus(ClinicStatus.ACTIVE);
        clinicRepository.save(clinic);
    }

    /**
     * Suspend clinic subscription
     */
    @Transactional
    public void suspend(UUID clinicId) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        clinic.setStatus(ClinicStatus.SUSPENDED);
        clinicRepository.save(clinic);
    }

    /**
     * Activate clinic (after suspension or expired trial)
     */
    @Transactional
    public void activate(UUID clinicId) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        clinic.setStatus(ClinicStatus.ACTIVE);
        clinicRepository.save(clinic);
    }

    /**
     * Mark clinic as expired trial
     */
    @Transactional
    public void markTrialExpired(UUID clinicId) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        if (clinic.getSubscriptionPlan() != SubscriptionPlan.TRIAL) {
            throw new BadRequestException("Clinic is not on trial plan");
        }

        clinic.setStatus(ClinicStatus.EXPIRED_TRIAL);
        clinicRepository.save(clinic);
    }

    /**
     * Validate if clinic has active subscription or trial
     * @throws BadRequestException if not active
     */
    public void validateActive(Clinic clinic) {
        if (!clinic.isSubscriptionActive()) {
            log.warn("Subscription validation failed for clinic: {}. Status: {}, Plan: {}, Trial: {} to {}, Sub: {} to {}, Now: {}, isSubActive: {}",
                    clinic.getId(), clinic.getStatus(), clinic.getSubscriptionPlan(),
                    clinic.getTrialStartDate(), clinic.getTrialEndDate(),
                    clinic.getSubscriptionStartDate(), clinic.getSubscriptionEndDate(),
                    LocalDate.now(), clinic.isSubscriptionActive());
            throw new BadRequestException(
                    "Clinic subscription is not active. Status: " + clinic.getStatus()
                            + ", Plan: " + clinic.getSubscriptionPlan());
        }
    }

    /**
     * Get subscription status for a clinic
     */
    public SubscriptionStatusDto getStatus(UUID clinicId) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        return new SubscriptionStatusDto(
                clinic.getSubscriptionPlan(),
                clinic.getStatus(),
                clinic.getTrialStartDate(),
                clinic.getTrialEndDate(),
                clinic.getSubscriptionStartDate(),
                clinic.getSubscriptionEndDate(),
                clinic.getRemainingDays(),
                clinic.isSubscriptionActive()
        );
    }

    public record SubscriptionStatusDto(
            SubscriptionPlan plan,
            ClinicStatus status,
            LocalDate trialStartDate,
            LocalDate trialEndDate,
            LocalDate subscriptionStartDate,
            LocalDate subscriptionEndDate,
            long remainingDays,
            boolean active
    ) {}
}

