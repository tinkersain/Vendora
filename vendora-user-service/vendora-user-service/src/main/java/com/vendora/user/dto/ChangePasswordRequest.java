package com.vendora.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of the change-password request. The new password follows the same rules as registration.
 */
public record ChangePasswordRequest(

        @NotBlank(message = "Current password is required")
        @Schema(description = "The password used to log in today", example = "CampusSecret@123")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
        @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).*$",
                message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character (@#$%^&+=!)")
        @Schema(description = "The new password", example = "NewSecret@456")
        String newPassword) {

    // Records print every field by default; this keeps passwords out of the logs.
    @Override
    public String toString() {
        return "ChangePasswordRequest[hidden]";
    }
}
