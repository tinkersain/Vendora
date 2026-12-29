package com.vendora.marketplace.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body for sending a chat message.
 */
public record ChatMessageRequest(

        @NotBlank(message = "Message is required")
        @Size(max = 1000, message = "Message must not exceed 1000 characters")
        @Schema(example = "Hi, is this textbook still available?")
        String message) {
}
