package com.vendora.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * USER PROFILE UPDATE REQUEST DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Carries user profile modifications (name and phone) submitted by an authenticated user.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
public class UserProfileUpdateRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name cannot exceed 150 characters")
    @Schema(description = "Updated full name", example = "Aarav Sharma")
    private String fullName;

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be a valid 10-digit mobile number")
    @Schema(description = "Updated 10-digit mobile number", example = "9876543210")
    private String phone;

    public UserProfileUpdateRequest() {
    }

    public UserProfileUpdateRequest(String fullName, String phone) {
        this.fullName = fullName;
        this.phone = phone;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
