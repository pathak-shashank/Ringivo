package com.ringivo.repository;

import com.ringivo.entity.Conversation;
import com.ringivo.entity.ConversationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID>, JpaSpecificationExecutor<Conversation> {

    Optional<Conversation> findByIdAndClinicId(UUID id, UUID clinicId);

    Optional<Conversation> findByClinicIdAndPatientId(UUID clinicId, UUID patientId);

    Page<Conversation> findByClinicIdAndPatientId(UUID clinicId, UUID patientId, Pageable pageable);

    long countByClinicIdAndUnreadCountGreaterThan(UUID clinicId, int unreadCount);

    long countByClinicIdAndAiEscalatedTrueAndStatusNot(UUID clinicId, ConversationStatus status);

    long countByClinicIdAndPatientId(UUID clinicId, UUID patientId);
}
