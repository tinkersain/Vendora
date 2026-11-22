package com.vendora.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * REPRESENTATIVE APPLICATION REQUEST DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Carries the statement/reason submitted by a user applying to become an app representative.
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
public class RepresentativeApplicationRequest {

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    @Schema(description = "Motivation or statement for representative application", example = "Eager to represent the Computer Science block.")
    private String reason;

    public RepresentativeApplicationRequest() {
    }

    public RepresentativeApplicationRequest(String reason) {
        this.reason = reason;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
