package com.ringivo.repository;

import com.ringivo.entity.IvrLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IvrLogRepository extends JpaRepository<IvrLog, UUID> {
    Page<IvrLog> findByClinicId(UUID clinicId, Pageable pageable);
}
