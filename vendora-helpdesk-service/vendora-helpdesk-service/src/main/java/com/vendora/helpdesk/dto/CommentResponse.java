package com.vendora.helpdesk.dto;

import java.time.LocalDateTime;

import com.vendora.helpdesk.entity.TicketComment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * COMMENT RESPONSE DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Response object returned when returning comment entries for a ticket thread.
 * Encapsulates the comment entity into a decoupled API representation.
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
@AllArgsConstructor
public class CommentResponse {

    // Unique comment ID
    private Long id;

    // Associated ticket ID
    private Long ticketId;

    // User ID of author
    private Long senderId;

    // Role string of author (STUDENT, MAINTENANCE_STAFF, etc.)
    private String senderRole;

    // Message body
    private String message;

    // Internal note visibility flag
    private Boolean isInternalNote;

    // Comment creation timestamp
    private LocalDateTime createdAt;

    /**
     * Factory method to convert a TicketComment entity into a CommentResponse DTO.
     *
     * @param comment The database entity to convert
     * @return Fully populated response DTO
     */
    public static CommentResponse fromEntity(TicketComment comment) {
        CommentResponse res = new CommentResponse();
        res.setId(comment.getId());
        res.setTicketId(comment.getTicketId());
        res.setSenderId(comment.getSenderId());
        res.setSenderRole(comment.getSenderRole());
        res.setMessage(comment.getMessage());
        res.setIsInternalNote(comment.getIsInternalNote());
        res.setCreatedAt(comment.getCreatedAt());
        return res;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(String senderRole) {
        this.senderRole = senderRole;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
