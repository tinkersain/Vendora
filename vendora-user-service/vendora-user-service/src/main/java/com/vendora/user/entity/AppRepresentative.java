package com.vendora.user.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * APP REPRESENTATIVE JPA ENTITY (DATABASE TABLE: "app_representatives")
 * ============================================================================
 * Tracks campus representative applications submitted by students or staff.
 * App representatives assist in scrap pickups, campus facility checks, and local moderation.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations generating getters and setters automatically.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "app_representatives")
public class AppRepresentative {

    /**
     * Primary Key: Application record identifier.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Foreign Key: ID of the user applying for representative status.
     */
    @Column(nullable = false)
    private Long userId;

    /**
     * Review status (PENDING, APPROVED, REJECTED).
     */
    @Column(nullable = false, length = 30)
    private String approvalStatus;

    /**
     * Admin user ID who reviewed and decided on the application.
     */
    private Long approvedBy;

    /**
     * Timestamp when the application was reviewed.
     */
    private LocalDateTime approvedAt;

    /**
     * Applicant's submitted statement or motivation for applying.
     */
    @Column(length = 500)
    private String reason;

    /**
     * Timestamp when the application was created.
     */
    private LocalDateTime createdAt;

    /**
     * JPA lifecycle callback setting creation timestamp and default PENDING status.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.approvalStatus == null) {
            this.approvalStatus = "PENDING";
        }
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Long getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Long approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
