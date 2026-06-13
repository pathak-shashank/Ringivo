package com.ringivo.repository;

import com.ringivo.entity.ConversationAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationAssignmentRepository extends JpaRepository<ConversationAssignment, UUID> {
    List<ConversationAssignment> findByConversationIdOrderByAssignedAtDesc(UUID conversationId);
}
