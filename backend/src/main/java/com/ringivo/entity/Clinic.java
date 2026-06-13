package com.ringivo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "clinics")
public class Clinic extends BaseAuditEntity {

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(nullable = false, length = 30)
    private String whatsappNumber;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(length = 140)
    private String ownerName;

    @Column(length = 100)
    private String specialization;

    @Column
    private Integer numberOfDoctors;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(nullable = false, length = 80)
    private String timezone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ClinicStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SubscriptionPlan subscriptionPlan;

    @Column
    private LocalDate trialStartDate;

    @Column
    private LocalDate trialEndDate;

    @Column
    private LocalDate subscriptionStartDate;

    @Column
    private LocalDate subscriptionEndDate;

    @Column(nullable = false)
    private boolean active;

    /**
     * Check if clinic's trial or subscription is currently active
     */
    public boolean isSubscriptionActive() {
        if (status != ClinicStatus.ACTIVE) {
            return false;
        }

        LocalDate now = LocalDate.now();

        // If on trial, check trial dates
        if (subscriptionPlan == SubscriptionPlan.TRIAL) {
            // If trial dates are missing but status is ACTIVE, assume it's a new or legacy clinic that should be active
            if (trialStartDate == null || trialEndDate == null) {
                return true;
            }
            return !now.isBefore(trialStartDate) && !now.isAfter(trialEndDate);
        }

        // If on paid plan, check subscription dates
        if (subscriptionStartDate == null || subscriptionEndDate == null) {
            // Similar logic for paid plans - if status is ACTIVE, allow if dates are missing (legacy data)
            return true;
        }
        return !now.isBefore(subscriptionStartDate) && !now.isAfter(subscriptionEndDate);
    }

    /**
     * Get remaining days on trial or subscription
     */
    public long getRemainingDays() {
        LocalDate now = LocalDate.now();

        if (subscriptionPlan == SubscriptionPlan.TRIAL && trialEndDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(now, trialEndDate);
        }

        if (subscriptionEndDate != null) {
            return java.time.temporal.ChronoUnit.DAYS.between(now, subscriptionEndDate);
        }

        return 0;
    }
}
