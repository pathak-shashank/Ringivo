package com.ringivo.service;

import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.Subscription;
import com.ringivo.entity.SubscriptionHistory;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.exception.BadRequestException;
import com.ringivo.repository.ClinicRepository;
import com.ringivo.repository.SubscriptionHistoryRepository;
import com.ringivo.repository.SubscriptionRepository;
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
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionHistoryRepository subscriptionHistoryRepository;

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

        // Create subscription record
        Subscription subscription = new Subscription();
        subscription.setClinicId(clinic.getId());
        subscription.setPlan(SubscriptionPlan.TRIAL);
        subscription.setStatus(ClinicStatus.ACTIVE);
        subscription.setStartDate(now);
        subscription.setEndDate(now.plusDays(TRIAL_DAYS));
        subscriptionRepository.save(subscription);

        // Record history
        recordHistory(clinic.getId(), null, SubscriptionPlan.TRIAL, "System", "Initial 7-day trial started");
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

        SubscriptionPlan oldPlan = clinic.getSubscriptionPlan();
        LocalDate now = LocalDate.now();
        clinic.setSubscriptionPlan(plan);
        clinic.setStatus(ClinicStatus.ACTIVE);
        clinic.setSubscriptionStartDate(now);
        clinic.setSubscriptionEndDate(now.plusDays(planDurationDays));
        clinic.setTrialStartDate(null);
        clinic.setTrialEndDate(null);
        clinicRepository.save(clinic);

        // Update subscription record
        Subscription subscription = subscriptionRepository.findByClinicId(clinicId)
                .orElse(new Subscription());
        subscription.setClinicId(clinicId);
        subscription.setPlan(plan);
        subscription.setStatus(ClinicStatus.ACTIVE);
        subscription.setStartDate(now);
        subscription.setEndDate(now.plusDays(planDurationDays));
        subscriptionRepository.save(subscription);

        // Record history
        recordHistory(clinicId, oldPlan, plan, "Admin", "Upgraded to " + plan);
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

        // Update subscription record
        Subscription subscription = subscriptionRepository.findByClinicId(clinicId)
                .orElseThrow(() -> new BadRequestException("Subscription record not found"));
        subscription.setStartDate(now);
        subscription.setEndDate(now.plusDays(planDurationDays));
        subscription.setStatus(ClinicStatus.ACTIVE);
        subscriptionRepository.save(subscription);

        // Record history
        recordHistory(clinicId, clinic.getSubscriptionPlan(), clinic.getSubscriptionPlan(), "Admin", "Subscription renewed for " + planDurationDays + " days");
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

        // Update subscription record
        subscriptionRepository.findByClinicId(clinicId).ifPresent(s -> {
            s.setStatus(ClinicStatus.SUSPENDED);
            subscriptionRepository.save(s);
        });

        // Record history
        recordHistory(clinicId, clinic.getSubscriptionPlan(), clinic.getSubscriptionPlan(), "Admin", "Subscription suspended");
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

        // Update subscription record
        subscriptionRepository.findByClinicId(clinicId).ifPresent(s -> {
            s.setStatus(ClinicStatus.ACTIVE);
            subscriptionRepository.save(s);
        });

        // Record history
        recordHistory(clinicId, clinic.getSubscriptionPlan(), clinic.getSubscriptionPlan(), "Admin", "Clinic reactivated");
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

        // Update subscription record
        subscriptionRepository.findByClinicId(clinicId).ifPresent(s -> {
            s.setStatus(ClinicStatus.EXPIRED_TRIAL);
            subscriptionRepository.save(s);
        });

        // Record history
        recordHistory(clinicId, SubscriptionPlan.TRIAL, SubscriptionPlan.TRIAL, "System", "Trial expired");
    }

    private void recordHistory(UUID clinicId, SubscriptionPlan oldPlan, SubscriptionPlan newPlan, String changedBy, String remarks) {
        SubscriptionHistory history = new SubscriptionHistory();
        history.setClinicId(clinicId);
        history.setOldPlan(oldPlan);
        history.setNewPlan(newPlan);
        history.setChangedBy(changedBy);
        history.setRemarks(remarks);
        subscriptionHistoryRepository.save(history);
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
    @Transactional(readOnly = true)
    public java.util.List<Subscription> listAll() {
        return subscriptionRepository.findAll();
    }

    @Transactional
    public void extendTrial(UUID clinicId, int additionalDays) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        if (clinic.getSubscriptionPlan() != SubscriptionPlan.TRIAL) {
            throw new BadRequestException("Clinic is not on trial");
        }

        LocalDate newEndDate = clinic.getTrialEndDate().plusDays(additionalDays);
        clinic.setTrialEndDate(newEndDate);
        clinicRepository.save(clinic);

        subscriptionRepository.findByClinicId(clinicId).ifPresent(s -> {
            s.setEndDate(newEndDate);
            subscriptionRepository.save(s);
        });

        recordHistory(clinicId, SubscriptionPlan.TRIAL, SubscriptionPlan.TRIAL, "Admin", "Trial extended by " + additionalDays + " days");
    }

    @Transactional
    public void updateSubscription(UUID clinicId, SubscriptionPlan plan, ClinicStatus status, LocalDate endDate) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new BadRequestException("Clinic not found"));

        SubscriptionPlan oldPlan = clinic.getSubscriptionPlan();
        clinic.setSubscriptionPlan(plan);
        clinic.setStatus(status);
        if (plan == SubscriptionPlan.TRIAL) {
            clinic.setTrialEndDate(endDate);
        } else {
            clinic.setSubscriptionEndDate(endDate);
        }
        clinicRepository.save(clinic);

        Subscription subscription = subscriptionRepository.findByClinicId(clinicId)
                .orElse(new Subscription());
        subscription.setClinicId(clinicId);
        subscription.setPlan(plan);
        subscription.setStatus(status);
        subscription.setEndDate(endDate);
        subscriptionRepository.save(subscription);

        recordHistory(clinicId, oldPlan, plan, "Admin", "Subscription manually updated. Status: " + status + ", End Date: " + endDate);
    }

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

