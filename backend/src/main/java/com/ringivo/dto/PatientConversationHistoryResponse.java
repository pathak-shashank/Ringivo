package com.ringivo.dto;

import com.ringivo.entity.ConversationStatus;

import java.time.Instant;

public record PatientConversationHistoryResponse(
        long totalConversations,
        Instant lastConversationDate,
        String lastMessage,
        ConversationStatus conversationStatus
) {
}
