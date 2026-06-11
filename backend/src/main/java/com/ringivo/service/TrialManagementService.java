package com.ringivo.service;

import com.ringivo.dto.ClinicExpiringTrialsResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;
import com.ringivo.repository.ClinicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrialManagementService {
    private final ClinicRepository clinicRepository;
    private final SubscriptionService subscriptionService;

    /**
     * Scheduled job to auto-expire trials that have reached their end date
     * Runs every day at midnight (0 0 * * * * = every day at 00:00)
     */
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void expireExpiredTrials() {
        LocalDate today = LocalDate.now();
        log.info("Running scheduled job to expire trials for date: {}", today);

        // Find all clinics with:
        // - TRIAL subscription plan
        // - Trial end date before or equal to today
        // - Status ACTIVE (not already expired)
        List<Clinic> expiredTrials = clinicRepository.findExpiringTrials(
            SubscriptionPlan.TRIAL,
            today,
            ClinicStatus.ACTIVE
        );

        if (expiredTrials.isEmpty()) {
            log.info("No trials to expire");
            return;
        }

        for (Clinic clinic : expiredTrials) {
            try {
                subscriptionService.markTrialExpired(clinic.getId());
                log.info("Trial marked as expired for clinic: {} (ID: {})", clinic.getName(), clinic.getId());

                // TODO: Send trial expired notification email
                // emailService.sendTrialExpiredNotification(clinic);
            } catch (Exception e) {
                log.error("Error expiring trial for clinic: {}", clinic.getId(), e);
            }
        }

        log.info("Completed expiring {} trials", expiredTrials.size());
    }

    /**
     * Get clinics with trials expiring within specified days
     * @param daysUntilExpiry - number of days from today
     * @return list of clinics with expiring trials
     */
    @Transactional(readOnly = true)
    public List<ClinicExpiringTrialsResponse> getExpiringTrials(int daysUntilExpiry) {
        LocalDate cutoff = LocalDate.now().plusDays(daysUntilExpiry);

        List<Clinic> expiringClinics = clinicRepository.findExpiringTrials(
            SubscriptionPlan.TRIAL,
            cutoff,
            ClinicStatus.ACTIVE
        );

        return expiringClinics.stream()
            .map(clinic -> new ClinicExpiringTrialsResponse(
                clinic.getId(),
                clinic.getName(),
                clinic.getTrialEndDate(),
                (int) ChronoUnit.DAYS.between(LocalDate.now(), clinic.getTrialEndDate())
            ))
            .collect(Collectors.toList());
    }

    /**
     * Extend trial for a clinic by specified days
     * Useful for SUPER_ADMIN to extend trials before they expire
     */
    @Transactional
    public void extendTrial(java.util.UUID clinicId, int additionalDays) {
        Clinic clinic = clinicRepository.findById(clinicId)
            .orElseThrow(() -> new com.ringivo.exception.BadRequestException("Clinic not found"));

        if (clinic.getSubscriptionPlan() != SubscriptionPlan.TRIAL) {
            throw new com.ringivo.exception.BadRequestException("Clinic is not on trial plan");
        }

        LocalDate newEndDate = clinic.getTrialEndDate().plusDays(additionalDays);
        clinic.setTrialEndDate(newEndDate);
        clinicRepository.save(clinic);

        log.info("Trial extended for clinic: {} until: {}", clinic.getName(), newEndDate);
    }

    /**
     * Get statistics about trial status
     */
    @Transactional(readOnly = true)
    public TrialStatistics getTrialStatistics() {
        long totalTrialClinics = clinicRepository.countBySubscriptionPlanAndStatus(
            SubscriptionPlan.TRIAL, ClinicStatus.ACTIVE);

        long expiringIn7Days = getExpiringTrials(7).size();
        long expiringIn14Days = getExpiringTrials(14).size();
        long expiredTrials = clinicRepository.countByStatus(ClinicStatus.EXPIRED_TRIAL);

        return new TrialStatistics(totalTrialClinics, expiringIn7Days, expiringIn14Days, expiredTrials);
    }

    /**
     * Trial statistics DTO
     */
    public record TrialStatistics(
        long totalActive,
        long expiringIn7Days,
        long expiringIn14Days,
        long expired
    ) {}
}

