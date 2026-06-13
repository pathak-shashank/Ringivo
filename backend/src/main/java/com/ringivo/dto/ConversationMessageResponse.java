package com.ringivo.dto;

import com.ringivo.entity.MessageType;
import com.ringivo.entity.SenderType;
import java.time.Instant;
import java.util.UUID;

public record ConversationMessageResponse(
        UUID id,
        UUID conversationId,
        SenderType senderType,
        String senderId,
        String message,
        MessageType messageType,
        String aiClassification,
        Double aiConfidence,
        Instant createdAt
) {
}
