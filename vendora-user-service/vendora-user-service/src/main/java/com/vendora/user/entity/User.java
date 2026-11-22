package com.vendora.user.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * USER JPA ENTITY (DATABASE TABLE: "users")
 * ============================================================================
 * Represents a registered campus member (student, faculty, staff, or admin).
 * Maps directly to the `users` table in the Vendora MySQL database.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations generating getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {

    /**
     * Primary Key: Autoincrement user ID.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Full name of the user.
     */
    @Column(nullable = false, length = 150)
    private String fullName;

    /**
     * Unique login email address.
     */
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /**
     * Optional 10-digit mobile phone number.
     */
    @Column(length = 20)
    private String phone;

    /**
     * Optional campus registration/student roll number (unique).
     */
    @Column(unique = true, length = 50)
    private String registrationNumber;

    /**
     * BCrypt cryptographic password hash. Plaintext is never stored.
     */
    @Column(nullable = false, length = 255)
    private String passwordHash;

    /**
     * System role (STUDENT, FACULTY, ADMIN, APP_REPRESENTATIVE, etc.).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Role role;

    /**
     * Lifecycle status (ACTIVE, INACTIVE, SUSPENDED).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccountStatus accountStatus;

    /**
     * Timestamp of record creation.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp of last record update.
     */
    private LocalDateTime updatedAt;

    /**
     * JPA lifecycle callback executed before inserting new user row.
     */
    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (accountStatus == null) {
            accountStatus = AccountStatus.ACTIVE;
        }
    }

    /**
     * JPA lifecycle callback executed before updating user row.
     */
    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
