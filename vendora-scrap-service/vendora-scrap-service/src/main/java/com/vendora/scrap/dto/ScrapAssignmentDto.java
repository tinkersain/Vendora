package com.vendora.scrap.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * SCRAP ASSIGNMENT REQUEST DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Request payload sent by administrators to assign a collection staff member
 * to a pending scrap pickup request.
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
public class ScrapAssignmentDto {

    // User ID of the assigned collection staff member
    @NotNull(message = "Collection staff ID is required")
    private Long assignedStaffId;

    public ScrapAssignmentDto() {
    }

    public ScrapAssignmentDto(Long assignedStaffId) {
        this.assignedStaffId = assignedStaffId;
    }

    public Long getAssignedStaffId() {
        return assignedStaffId;
    }

    public void setAssignedStaffId(Long assignedStaffId) {
        this.assignedStaffId = assignedStaffId;
    }
}
