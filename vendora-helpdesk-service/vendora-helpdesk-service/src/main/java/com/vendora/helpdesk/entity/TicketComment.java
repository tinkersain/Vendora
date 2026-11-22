package com.vendora.helpdesk.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * TICKET COMMENT JPA ENTITY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Maps to MySQL table 'ticket_comments'. Stores messages, questions, updates,
 * and internal notes associated with a specific maintenance ticket.
 *
 * KEY FEATURES:
 * - Links to parent ticket via ticketId.
 * - Records senderId and senderRole (e.g. STUDENT, MAINTENANCE_STAFF, ADMIN, SYSTEM).
 * - isInternalNote flag: Internal staff-only notes are hidden from regular students.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getter and setter methods.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ticket_comments")
public class TicketComment {

    // Primary key auto-incremented by the database
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Foreign reference to the associated helpdesk ticket ID
    @Column(nullable = false)
    private Long ticketId;

    // ID of the user who authored this comment or note
    @Column(nullable = false)
    private Long senderId;

    // Role of author at time of commenting (STUDENT, MAINTENANCE_STAFF, ADMIN, SYSTEM)
    @Column(nullable = false, length = 50)
    private String senderRole;

    // Comment text content
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    // True if note is private for staff/admin eyes only, false for student-visible comments
    @Column(nullable = false)
    private Boolean isInternalNote = false;

    // Timestamp when comment was created
    private LocalDateTime createdAt;

    public TicketComment() {
    }

    /**
     * Parameterized constructor for convenient instantiation with default fallback for isInternalNote.
     */
    public TicketComment(Long ticketId, Long senderId, String senderRole, String message, Boolean isInternalNote) {
        this.ticketId = ticketId;
        this.senderId = senderId;
        this.senderRole = senderRole;
        this.message = message;
        this.isInternalNote = isInternalNote != null ? isInternalNote : false;
    }

    /**
     * JPA pre-persist lifecycle hook: sets creation timestamp and guarantees isInternalNote boolean.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.isInternalNote == null) {
            this.isInternalNote = false;
        }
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
