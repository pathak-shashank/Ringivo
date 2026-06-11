package com.ringivo.repository;

import com.ringivo.entity.MissedCallEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MissedCallEventRepository extends JpaRepository<MissedCallEvent, UUID> {
    List<MissedCallEvent> findByMissedCallIdOrderByEventAtAsc(UUID missedCallId);
}
