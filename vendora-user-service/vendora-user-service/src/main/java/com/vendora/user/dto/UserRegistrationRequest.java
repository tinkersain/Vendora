package com.vendora.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * USER REGISTRATION REQUEST DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Carries registration data for a new campus account.
 * Enforces strong password complexity, email formatting, and 10-digit mobile number rules.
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
public class UserRegistrationRequest {

    @NotBlank(message = "Full name is required")
    @Schema(description = "Full name of the applicant", example = "Aarav Sharma")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Campus email address", example = "aarav@campus.edu")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be a valid 10-digit mobile number")
    @Schema(description = "10-digit mobile number", example = "9876543210")
    private String phone;

    @Schema(description = "Optional university registration/roll number", example = "2026-CS-042")
    private String registrationNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).*$", 
             message = "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character (@#$%^&+=!)")
    @Schema(description = "Plaintext password meeting complexity criteria", example = "CampusSecret@123")
    private String password;

    public UserRegistrationRequest() {
    }

    public UserRegistrationRequest(String fullName, String email, String phone, String registrationNumber, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.registrationNumber = registrationNumber;
        this.password = password;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
