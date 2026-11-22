package com.vendora.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * LOGIN REQUEST DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Encapsulates the credentials submitted by a user attempting to log into Vendora.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate code.
 * - Explicit Accessors & Constructors: Guarantees full compatibility across all
 *   IDEs (Eclipse, STS, IntelliJ, VS Code) without requiring Lombok agent setup.
 * ============================================================================
 */
@Getter
@Setter
public class LoginRequest {

    /**
     * User's registered campus email address.
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Schema(description = "User email address", example = "student@vendora.com")
    private String email;

    /**
     * User's plaintext password submitted for authentication.
     */
    @NotBlank(message = "Password is required")
    @Schema(description = "Plaintext password", example = "Password@123")
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
