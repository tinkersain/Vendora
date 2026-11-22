package com.vendora.helpdesk.dto;

import java.time.LocalDateTime;

import com.vendora.helpdesk.entity.Ticket;
import com.vendora.helpdesk.entity.TicketCategory;
import com.vendora.helpdesk.entity.TicketPriority;
import com.vendora.helpdesk.entity.TicketStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * TICKET RESPONSE DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Clean data transfer object representing a ticket returned by the API.
 * Contains core entity properties plus aggregated metadata such as comment count.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating manual getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {

    // Database ID of ticket
    private Long id;

    // Formatted ticket reference code (e.g., HD-91A2B3C4)
    private String ticketNumber;

    // User ID of person who created ticket
    private Long userId;

    // Issue title
    private String title;

    // Detailed description
    private String description;

    // Category of issue
    private TicketCategory category;

    // Urgency priority
    private TicketPriority priority;

    // Current state in ticket lifecycle
    private TicketStatus status;

    // Physical campus location
    private String location;

    // User ID of assigned maintenance staff (null if unassigned)
    private Long assignedStaffId;

    // Notes written when resolved
    private String resolutionNotes;

    // Creation timestamp
    private LocalDateTime createdAt;

    // Last update timestamp
    private LocalDateTime updatedAt;

    // Resolved timestamp (null if not yet resolved)
    private LocalDateTime resolvedAt;

    // Number of comments in the ticket discussion thread
    private int commentCount;

    /**
     * Factory method: constructs a TicketResponse from a Ticket entity and comment count.
     *
     * @param ticket The entity to map
     * @param commentCount Number of associated comments
     * @return Mapped TicketResponse DTO
     */
    public static TicketResponse fromEntity(Ticket ticket, int commentCount) {
        TicketResponse res = new TicketResponse();
        res.setId(ticket.getId());
        res.setTicketNumber(ticket.getTicketNumber());
        res.setUserId(ticket.getUserId());
        res.setTitle(ticket.getTitle());
        res.setDescription(ticket.getDescription());
        res.setCategory(ticket.getCategory());
        res.setPriority(ticket.getPriority());
        res.setStatus(ticket.getStatus());
        res.setLocation(ticket.getLocation());
        res.setAssignedStaffId(ticket.getAssignedStaffId());
        res.setResolutionNotes(ticket.getResolutionNotes());
        res.setCreatedAt(ticket.getCreatedAt());
        res.setUpdatedAt(ticket.getUpdatedAt());
        res.setResolvedAt(ticket.getResolvedAt());
        res.setCommentCount(commentCount);
        return res;
    }

    /**
     * Overloaded factory method defaulting commentCount to 0.
     *
     * @param ticket The entity to map
     * @return Mapped TicketResponse DTO
     */
    public static TicketResponse fromEntity(Ticket ticket) {
        return fromEntity(ticket, 0);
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

    public int getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }
}
