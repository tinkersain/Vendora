package com.vendora.marketplace.dto;

import java.time.LocalDateTime;

/**
 * One chat between a buyer and a seller. The title is null when the listing was deleted.
 */
public record ConversationResponse(
        Long id,
        Long listingId,
        String listingTitle,
        Long buyerId,
        Long sellerId,
        LocalDateTime createdAt,
        LocalDateTime lastMessageAt) {
}
