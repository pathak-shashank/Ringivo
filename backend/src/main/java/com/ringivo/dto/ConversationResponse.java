package com.ringivo.dto;

import com.ringivo.entity.ConversationStatus;
import com.ringivo.entity.ConversationType;
import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(
        UUID id,
        PatientResponse patient,
        ConversationStatus status,
        ConversationType conversationType,
        String source,
        UUID assignedUserId,
        String assignedUserName,
        int unreadCount,
        String lastMessage,
        Instant lastMessageAt,
        Instant lastMessageTime,
        boolean aiEscalated,
        Instant createdAt,
        Instant updatedAt
) {
}
