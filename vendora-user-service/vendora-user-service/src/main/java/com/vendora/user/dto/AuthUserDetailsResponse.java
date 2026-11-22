package com.vendora.user.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * AUTH USER DETAILS RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Sent to the Auth Service via the internal Feign client for login verification.
 * Carries the BCrypt password hash, user ID, role, and account status.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations generating getters and setters automatically.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
public class AuthUserDetailsResponse {

    private Long id;
    private String email;
    private String passwordHash;
    private String role;
    private String accountStatus;

    public AuthUserDetailsResponse() {
    }

    public AuthUserDetailsResponse(Long id, String email, String passwordHash, String role, String accountStatus) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.accountStatus = accountStatus;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }
}
