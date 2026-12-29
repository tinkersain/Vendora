package com.vendora.marketplace.dto;

import java.time.LocalDateTime;

/**
 * One chat message as returned to the client.
 */
public record ChatMessageResponse(
        Long id,
        Long conversationId,
        Long senderId,
        String message,
        LocalDateTime sentAt) {
}
