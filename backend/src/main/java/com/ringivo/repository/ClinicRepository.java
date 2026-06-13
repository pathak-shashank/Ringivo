package com.ringivo.repository;

import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicStatus;
import com.ringivo.entity.SubscriptionPlan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClinicRepository extends JpaRepository<Clinic, UUID> {
    List<Clinic> findByActiveTrue();

    Optional<Clinic> findByWhatsappNumber(String whatsappNumber);

    // Admin dashboard queries
    long countByStatus(ClinicStatus status);

    long countBySubscriptionPlanAndStatus(SubscriptionPlan plan, ClinicStatus status);

    List<Clinic> findBySubscriptionPlanAndTrialEndDateBefore(SubscriptionPlan plan, LocalDate date);

    @Query("SELECT c FROM Clinic c WHERE c.subscriptionPlan = :plan AND c.trialEndDate <= :cutoff AND c.status = :status")
    List<Clinic> findExpiringTrials(
        @Param("plan") SubscriptionPlan plan,
        @Param("cutoff") LocalDate cutoff,
        @Param("status") ClinicStatus status
    );

    Page<Clinic> findByStatus(ClinicStatus status, Pageable pageable);

    Page<Clinic> findBySubscriptionPlan(SubscriptionPlan plan, Pageable pageable);

    Page<Clinic> findByStatusAndSubscriptionPlan(ClinicStatus status, SubscriptionPlan plan, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Clinic c WHERE c.subscriptionPlan != com.ringivo.entity.SubscriptionPlan.TRIAL AND c.status = com.ringivo.entity.ClinicStatus.ACTIVE GROUP BY c.subscriptionPlan")
    List<Long> countActiveClinicsByPlan();
}
