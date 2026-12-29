package com.vendora.marketplace.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vendora.marketplace.dto.ChatMessageRequest;
import com.vendora.marketplace.dto.ChatMessageResponse;
import com.vendora.marketplace.dto.ConversationResponse;
import com.vendora.marketplace.service.ConversationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * REST endpoints for the chat between buyers and sellers.
 */
@RestController
@RequestMapping("/api/listings/conversations")
@Tag(name = "Marketplace Chat Controller", description = "Endpoints for buyer and seller chat about a listing")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    /**
     * POST /api/listings/conversations/start?listingId=1
     */
    @Operation(summary = "Buyer opens the chat about a listing (Creates it the first time)")
    @PostMapping("/start")
    public ResponseEntity<ConversationResponse> start(
            @RequestParam Long listingId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(conversationService.start(listingId, userId));
    }

    /**
     * GET /api/listings/conversations/my
     */
    @Operation(summary = "List my chats as buyer or seller, most recently active first")
    @GetMapping("/my")
    public ResponseEntity<List<ConversationResponse>> getMine(
            @Parameter(hidden = true) @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(conversationService.getMine(userId));
    }

    /**
     * GET /api/listings/conversations/{conversationId}/messages
     */
    @Operation(summary = "Get messages of a chat, oldest first (Buyer or seller of the chat only)")
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable Long conversationId,
            @Parameter(description = "Return only messages newer than this message ID")
            @RequestParam(defaultValue = "0") Long afterId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(conversationService.getMessages(conversationId, userId, afterId));
    }

    /**
     * POST /api/listings/conversations/{conversationId}/messages
     */
    @Operation(summary = "Send a chat message (Buyer or seller of the chat only)")
    @PostMapping("/{conversationId}/messages")
    public ResponseEntity<ChatMessageResponse> send(
            @PathVariable Long conversationId,
            @Parameter(hidden = true) @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody ChatMessageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(conversationService.send(conversationId, userId, request));
    }
}
