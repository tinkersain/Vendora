package com.vendora.helpdesk.dto;

import com.vendora.helpdesk.entity.TicketCategory;
import com.vendora.helpdesk.entity.TicketPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * TICKET CREATE REQUEST DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Request payload sent by a student or staff member when creating a new
 * maintenance ticket in the Vendora system.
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
public class TicketCreateRequest {

    // Issue summary title
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    private String title;

    // Detailed description of the problem
    @NotBlank(message = "Description is required")
    private String description;

    // Maintenance domain category
    @NotNull(message = "Category is required")
    private TicketCategory category;

    // Ticket urgency priority (defaults to MEDIUM)
    private TicketPriority priority = TicketPriority.MEDIUM;

    // Physical campus room / location
    @NotBlank(message = "Location is required (e.g. Block A, Room 302)")
    @Size(max = 150, message = "Location cannot exceed 150 characters")
    private String location;

    public TicketCreateRequest() {
    }

    public TicketCreateRequest(String title, String description, TicketCategory category, TicketPriority priority, String location) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority != null ? priority : TicketPriority.MEDIUM;
        this.location = location;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
