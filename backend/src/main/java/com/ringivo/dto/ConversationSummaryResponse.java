package com.ringivo.dto;

public record ConversationSummaryResponse(
        long unreadCount,
        long aiEscalatedCount
) {
}
