package com.ringivo.repository;

import com.ringivo.entity.ConversationMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationMessageRepository extends JpaRepository<ConversationMessage, UUID> {
    Page<ConversationMessage> findByConversationIdOrderByCreatedAtDesc(UUID conversationId, Pageable pageable);

    List<ConversationMessage> findTop50ByConversation_Patient_IdAndConversation_Clinic_IdOrderByCreatedAtDesc(UUID patientId, UUID clinicId);
}
