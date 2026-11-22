package com.vendora.helpdesk.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * HELPDESK TICKET JPA ENTITY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Maps to the MySQL database table 'helpdesk_tickets'. Represents a campus
 * maintenance request submitted by a student or staff member.
 *
 * KEY ATTRIBUTES:
 * - ticketNumber: Human-readable unique identifier (e.g., HD-A1B2C3D4).
 * - userId: Foreign reference to the student who raised the ticket.
 * - assignedStaffId: Foreign reference to the technician assigned.
 * - category, priority, status: Enumerated domain classifications.
 * - resolutionNotes: Detailed notes added upon resolving the issue.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations supported for IDEs with Lombok agent.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "helpdesk_tickets")
public class Ticket {

    // Primary key auto-incremented by the database
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique reference number generated when the ticket is created
    @Column(nullable = false, unique = true, length = 50)
    private String ticketNumber;

    // ID of the user (student/faculty) who filed this ticket
    @Column(nullable = false)
    private Long userId;

    // Brief summary of the problem (e.g., "Air conditioner leaking water")
    @Column(nullable = false, length = 200)
    private String title;

    // Detailed explanation of what is broken or malfunctioning
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    // Category of maintenance (ELECTRICAL, PLUMBING, etc.) stored as String
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TicketCategory category;

    // Urgency level (LOW, MEDIUM, HIGH, URGENT) stored as String
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketPriority priority;

    // Current lifecycle status (OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, CANCELLED)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status;

    // Physical campus location (e.g. "Science Block, Lab 304, Desk 12")
    @Column(nullable = false, length = 150)
    private String location;

    // ID of the technician or maintenance staff assigned to work on this ticket (nullable if unassigned)
    private Long assignedStaffId;

    // Explanatory note written by technician when fixing or resolving the ticket
    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;

    // Audit timestamp when the record was initially inserted
    private LocalDateTime createdAt;

    // Audit timestamp when the record was last modified
    private LocalDateTime updatedAt;

    // Audit timestamp when the ticket reached RESOLVED status
    private LocalDateTime resolvedAt;

    /**
     * JPA lifecycle hook executed automatically right before INSERT into the database.
     * Sets creation timestamps and defaults for status and priority if not provided.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = TicketStatus.OPEN;
        }
        if (this.priority == null) {
            this.priority = TicketPriority.MEDIUM;
        }
    }

    /**
     * JPA lifecycle hook executed automatically right before UPDATE in the database.
     * Updates the last modified timestamp.
     */
    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Long getAssignedStaffId() {
        return assignedStaffId;
    }

    public void setAssignedStaffId(Long assignedStaffId) {
        this.assignedStaffId = assignedStaffId;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
