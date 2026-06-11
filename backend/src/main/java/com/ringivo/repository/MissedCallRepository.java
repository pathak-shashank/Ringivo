package com.ringivo.repository;

import com.ringivo.entity.MissedCall;
import com.ringivo.entity.MissedCallStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface MissedCallRepository extends JpaRepository<MissedCall, UUID> {
    Optional<MissedCall> findByIdAndClinicId(UUID id, UUID clinicId);

    Page<MissedCall> findByClinicId(UUID clinicId, Pageable pageable);

    long countByClinicIdAndReceivedAtBetween(UUID clinicId, OffsetDateTime from, OffsetDateTime to);

    long countByClinicIdAndRecoveredTrue(UUID clinicId);

    long countByClinicIdAndStatus(UUID clinicId, MissedCallStatus status);

    long countByRecovered(boolean b);
}
