package com.vendora.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * COMMENT CREATE REQUEST DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Data Transfer Object representing the JSON payload sent by a client to post
 * a new message or internal note on an existing helpdesk ticket.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
public class CommentCreateRequest {

    // Comment text content with validation
    @NotBlank(message = "Comment message cannot be empty")
    @Size(max = 2000, message = "Comment message cannot exceed 2000 characters")
    private String message;

    // Optional indicator whether this note is private to maintenance staff
    private Boolean isInternalNote = false;

    public CommentCreateRequest() {
    }

    public CommentCreateRequest(String message, Boolean isInternalNote) {
        this.message = message;
        this.isInternalNote = isInternalNote != null ? isInternalNote : false;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Boolean getIsInternalNote() {
        return isInternalNote;
    }

    public void setIsInternalNote(Boolean isInternalNote) {
        this.isInternalNote = isInternalNote;
    }
}
