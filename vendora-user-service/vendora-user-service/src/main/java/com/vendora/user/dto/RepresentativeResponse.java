package com.vendora.user.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * REPRESENTATIVE RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Carries the representative application details and review status.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating manual getters and setters.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
public class RepresentativeResponse {

    @Schema(description = "Application ID", example = "1")
    private Long id;

    @Schema(description = "Applicant User ID", example = "5")
    private Long userId;

    @Schema(description = "Applicant full name", example = "Aarav Sharma")
    private String userName;

    @Schema(description = "Applicant email", example = "aarav@campus.edu")
    private String userEmail;

    @Schema(description = "Approval Status", example = "PENDING")
    private String approvalStatus;

    @Schema(description = "Admin User ID who reviewed application", example = "1")
    private Long approvedBy;

    @Schema(description = "Timestamp when application was reviewed")
    private LocalDateTime approvedAt;

    @Schema(description = "Application statement")
    private String reason;

    @Schema(description = "Application creation timestamp")
    private LocalDateTime createdAt;

    public RepresentativeResponse() {
    }

    public RepresentativeResponse(Long id, Long userId, String approvalStatus, Long approvedBy,
                                  LocalDateTime approvedAt, String reason, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.approvalStatus = approvalStatus;
        this.approvedBy = approvedBy;
        this.approvedAt = approvedAt;
        this.reason = reason;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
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
