package com.vendora.auth.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * AUTH USER DETAILS DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Models the internal user authentication record received from User Service.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok generates boilerplate accessor and mutator methods.
 * - Explicit Accessors: Guarantees full compatibility across all IDEs (Eclipse, STS).
 * ============================================================================
 */
@Getter
@Setter
public class AuthUserDetails {

    private Long id;
    private String email;
    private String passwordHash;
    private String role;
    private String accountStatus;

    public AuthUserDetails() {
    }

    public AuthUserDetails(Long id, String email, String passwordHash, String role, String accountStatus) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.accountStatus = accountStatus;
    }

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
