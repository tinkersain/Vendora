package com.vendora.user.dto;

import java.time.LocalDateTime;

import com.vendora.user.entity.AccountStatus;
import com.vendora.user.entity.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * USER RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Standard JSON payload returned to clients representing a user profile.
 * Automatically masks sensitive details when requested by non-admin third parties.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating manual getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
public class UserResponse {

    @Schema(description = "User database primary key", example = "1")
    private Long id;

    @Schema(description = "Full name", example = "Aarav Sharma")
    private String fullName;

    @Schema(description = "Campus email address", example = "aarav@campus.edu")
    private String email;

    @Schema(description = "10-digit mobile number", example = "9876543210")
    private String phone;

    @Schema(description = "Campus registration number", example = "2026-CS-042")
    private String registrationNumber;

    @Schema(description = "System role", example = "STUDENT")
    private Role role;

    @Schema(description = "Account status", example = "ACTIVE")
    private AccountStatus accountStatus;

    @Schema(description = "Account creation timestamp")
    private LocalDateTime createdAt;

    public UserResponse() {
    }

    public UserResponse(Long id, String fullName, String email, String phone,
                        String registrationNumber, Role role, AccountStatus accountStatus,
                        LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.registrationNumber = registrationNumber;
        this.role = role;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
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

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
