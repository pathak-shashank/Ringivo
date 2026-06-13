package com.ringivo.repository;

import com.ringivo.entity.MissedCall;
import com.ringivo.entity.MissedCallStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MissedCallRepository extends JpaRepository<MissedCall, UUID> {
    Optional<MissedCall> findByIdAndClinicId(UUID id, UUID clinicId);

    Page<MissedCall> findByClinicId(UUID clinicId, Pageable pageable);

    Page<MissedCall> findByClinicIdAndPatientMobile(UUID clinicId, String patientMobile, Pageable pageable);

    List<MissedCall> findTop50ByClinicIdAndPatientMobileOrderByReceivedAtDesc(UUID clinicId, String patientMobile);

    Optional<MissedCall> findTopByPatientMobileOrderByReceivedAtDesc(String patientMobile);

    Optional<MissedCall> findTopByClinicIdAndPatientMobileOrderByReceivedAtDesc(UUID clinicId, String patientMobile);

    long countByClinicIdAndReceivedAtBetween(UUID clinicId, OffsetDateTime from, OffsetDateTime to);

    long countByClinicIdAndRecoveredTrue(UUID clinicId);

    long countByClinicIdAndStatus(UUID clinicId, MissedCallStatus status);
    List<MissedCall> findByClinicIdAndStatusOrderByReceivedAtDesc(UUID clinicId, MissedCallStatus status);

    long countByRecovered(boolean b);
}
