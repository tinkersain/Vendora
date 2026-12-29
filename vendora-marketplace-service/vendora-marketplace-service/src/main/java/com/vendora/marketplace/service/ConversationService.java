package com.vendora.marketplace.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.marketplace.dto.ChatMessageRequest;
import com.vendora.marketplace.dto.ChatMessageResponse;
import com.vendora.marketplace.dto.ConversationResponse;
import com.vendora.marketplace.entity.ChatMessage;
import com.vendora.marketplace.entity.Conversation;
import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.repository.ChatMessageRepository;
import com.vendora.marketplace.repository.ConversationRepository;
import com.vendora.marketplace.repository.ListingRepository;

/**
 * Chat between a buyer and a seller about one listing.
 * Only these two people may read or write messages in it.
 */
@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final ListingRepository listingRepository;

    public ConversationService(
            ConversationRepository conversationRepository,
            ChatMessageRepository messageRepository,
            ListingRepository listingRepository) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.listingRepository = listingRepository;
    }

    /**
     * Returns the buyer's chat about a listing, creating it the first time.
     * Sold listings are allowed, so both sides can still arrange the pickup.
     */
    @Transactional
    public ConversationResponse start(Long listingId, Long buyerId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing not found with ID: " + listingId));

        if (listing.getSellerId().equals(buyerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "You cannot start a conversation about your own listing");
        }

        Conversation conversation = conversationRepository.findByListingIdAndBuyerId(listingId, buyerId)
                .orElseGet(() -> {
                    Conversation created = new Conversation();
                    created.setListingId(listingId);
                    created.setBuyerId(buyerId);
                    created.setSellerId(listing.getSellerId());
                    return conversationRepository.save(created);
                });
        return toResponse(conversation, listing.getTitle());
    }

    /**
     * Lists all chats of a user, as buyer or seller.
     */
    @Transactional(readOnly = true)
    public List<ConversationResponse> getMine(Long userId) {
        List<Conversation> conversations = conversationRepository.findAllForUser(userId);

        // Load all listing titles with one query
        Map<Long, String> titles = listingRepository
                .findAllById(conversations.stream().map(Conversation::getListingId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Listing::getId, Listing::getTitle));

        return conversations.stream()
                .map(conversation -> toResponse(conversation, titles.get(conversation.getListingId())))
                .toList();
    }

    /**
     * Returns messages newer than afterId. Use 0 to get the whole chat.
     */
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(Long conversationId, Long userId, Long afterId) {
        findForParticipant(conversationId, userId);
        return messageRepository.findByConversationIdAndIdGreaterThanOrderById(conversationId, afterId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ChatMessageResponse send(Long conversationId, Long senderId, ChatMessageRequest request) {
        Conversation conversation = findForParticipant(conversationId, senderId);

        ChatMessage message = new ChatMessage();
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setMessage(request.message().trim());
        ChatMessage saved = messageRepository.save(message);

        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);
        return toResponse(saved);
    }

    // Security check: strangers must not read or write in someone else's chat
    private Conversation findForParticipant(Long conversationId, Long userId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Conversation not found with ID: " + conversationId));

        if (!conversation.getBuyerId().equals(userId) && !conversation.getSellerId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You are not part of this conversation");
        }
        return conversation;
    }

    private ConversationResponse toResponse(Conversation conversation, String listingTitle) {
        return new ConversationResponse(
                conversation.getId(),
                conversation.getListingId(),
                listingTitle,
                conversation.getBuyerId(),
                conversation.getSellerId(),
                conversation.getCreatedAt(),
                conversation.getLastMessageAt());
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getConversationId(),
                message.getSenderId(),
                message.getMessage(),
                message.getSentAt());
    }
}
