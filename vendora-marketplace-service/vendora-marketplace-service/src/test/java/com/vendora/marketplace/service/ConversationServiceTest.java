package com.vendora.marketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.marketplace.dto.ChatMessageRequest;
import com.vendora.marketplace.entity.ChatMessage;
import com.vendora.marketplace.entity.Conversation;
import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.repository.ChatMessageRepository;
import com.vendora.marketplace.repository.ConversationRepository;
import com.vendora.marketplace.repository.ListingRepository;

/**
 * Unit tests for the chat. Seller = 10, buyer = 20, stranger = 30.
 */
class ConversationServiceTest {

    private final ConversationRepository conversations = mock(ConversationRepository.class);
    private final ChatMessageRepository messages = mock(ChatMessageRepository.class);
    private final ListingRepository listings = mock(ListingRepository.class);
    private final ConversationService service = new ConversationService(conversations, messages, listings);

    private final Listing listing = new Listing();
    private final Conversation conversation = new Conversation();

    @BeforeEach
    void setUp() {
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setTitle("Lamp");
        conversation.setId(5L);
        conversation.setListingId(1L);
        conversation.setBuyerId(20L);
        conversation.setSellerId(10L);
        when(listings.findById(1L)).thenReturn(Optional.of(listing));
        when(conversations.findById(5L)).thenReturn(Optional.of(conversation));
        when(conversations.save(any())).thenAnswer(i -> i.getArgument(0));
        when(messages.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    @DisplayName("start - Creates a chat with the listing's seller")
    void startCreates() {
        var response = service.start(1L, 20L);
        assertEquals(10L, response.sellerId());
        assertEquals(20L, response.buyerId());
        assertEquals("Lamp", response.listingTitle());
    }

    @Test
    @DisplayName("start - Returns the existing chat the second time")
    void startReusesExisting() {
        when(conversations.findByListingIdAndBuyerId(1L, 20L)).thenReturn(Optional.of(conversation));
        assertEquals(5L, service.start(1L, 20L).id());
        verify(conversations, never()).save(any());
    }

    @Test
    @DisplayName("start - Rejects the seller and unknown listings")
    void startRejected() {
        assertStatus(HttpStatus.BAD_REQUEST, () -> service.start(1L, 10L));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.start(99L, 20L));
    }

    @Test
    @DisplayName("Strangers cannot read or send messages")
    void strangersAreBlocked() {
        assertStatus(HttpStatus.FORBIDDEN, () -> service.getMessages(5L, 30L, 0L));
        assertStatus(HttpStatus.FORBIDDEN, () -> service.send(5L, 30L, new ChatMessageRequest("Hi")));
        assertStatus(HttpStatus.NOT_FOUND, () -> service.getMessages(6L, 20L, 0L));
        verify(messages, never()).save(any());
    }

    @Test
    @DisplayName("Buyer and seller can both send, and the chat becomes the latest one")
    void participantsCanSend() {
        assertEquals("Hi", service.send(5L, 20L, new ChatMessageRequest("  Hi ")).message());
        assertEquals(10L, service.send(5L, 10L, new ChatMessageRequest("Hello")).senderId());
        assertNotNull(conversation.getLastMessageAt());
    }

    @Test
    @DisplayName("getMessages - Returns only messages after the given ID")
    void getMessages() {
        ChatMessage message = new ChatMessage();
        message.setId(8L);
        when(messages.findByConversationIdAndIdGreaterThanOrderById(5L, 7L)).thenReturn(List.of(message));
        assertEquals(8L, service.getMessages(5L, 20L, 7L).get(0).id());
    }

    @Test
    @DisplayName("getMine - Adds the title, or null when the listing was deleted")
    void getMine() {
        Conversation deleted = new Conversation();
        deleted.setListingId(2L);
        when(conversations.findAllForUser(20L)).thenReturn(List.of(conversation, deleted));
        when(listings.findAllById(List.of(1L, 2L))).thenReturn(List.of(listing));

        var result = service.getMine(20L);
        assertEquals("Lamp", result.get(0).listingTitle());
        assertNull(result.get(1).listingTitle());
    }

    private void assertStatus(HttpStatus expected, Executable action) {
        assertEquals(expected, assertThrows(ResponseStatusException.class, action).getStatusCode());
    }
}
