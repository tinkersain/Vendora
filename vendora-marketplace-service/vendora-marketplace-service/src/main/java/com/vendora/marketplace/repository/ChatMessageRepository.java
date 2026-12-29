package com.vendora.marketplace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vendora.marketplace.entity.ChatMessage;

/**
 * Reads and writes the "chat_messages" table.
 */
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Messages newer than the given ID, oldest first
    List<ChatMessage> findByConversationIdAndIdGreaterThanOrderById(Long conversationId, Long afterId);
}
