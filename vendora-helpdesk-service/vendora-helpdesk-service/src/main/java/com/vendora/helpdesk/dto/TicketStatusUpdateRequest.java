package com.vendora.helpdesk.dto;

import com.vendora.helpdesk.entity.TicketStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * TICKET STATUS UPDATE REQUEST DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Request payload sent to transition a ticket between lifecycle states
 * (e.g., ASSIGNED -> IN_PROGRESS, IN_PROGRESS -> RESOLVED, etc.).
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
public class TicketStatusUpdateRequest {

    // Target lifecycle status
    @NotNull(message = "New ticket status is required")
    private TicketStatus status;

    // Optional technician explanation or closing notes
    private String resolutionNotes;

    public TicketStatusUpdateRequest() {
    }

    public TicketStatusUpdateRequest(TicketStatus status, String resolutionNotes) {
        this.status = status;
        this.resolutionNotes = resolutionNotes;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}
