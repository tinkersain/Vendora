package com.vendora.marketplace.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vendora.marketplace.entity.Conversation;

/**
 * Reads and writes the "conversations" table.
 */
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByListingIdAndBuyerId(Long listingId, Long buyerId);

    // All chats where the user is the buyer or the seller, most recently active first
    @Query("select c from Conversation c where c.buyerId = :userId or c.sellerId = :userId order by c.lastMessageAt desc")
    List<Conversation> findAllForUser(@Param("userId") Long userId);
}
