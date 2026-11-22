package com.vendora.scrap.entity;

import java.math.BigDecimal;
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
 * SCRAP REQUEST JPA ENTITY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Maps to MySQL database table 'scrap_requests'. Represents a student's
 * recyclable scrap pickup request on campus.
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
@Entity
@Table(name = "scrap_requests")
public class ScrapRequest {

    // Primary key auto-incremented by database
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Student user ID who filed this scrap collection request
    @Column(nullable = false)
    private Long userId;

    // Material classification enum (e.g. PAPER, METAL, PLASTIC)
    @Enumerated(EnumType.STRING)
    @Column(name = "material_type", nullable = false, length = 30)
    private ScrapMaterialType materialType;

    // Optional user description of the items to be collected
    @Column(length = 1000)
    private String description;

    // Estimated quantity value with two decimal precision
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedQuantity;

    // Unit of measure (KG, PIECES, BAGS, BOXES)
    @Enumerated(EnumType.STRING)
    @Column(name = "quantity_unit", nullable = false, length = 20)
    private QuantityUnit quantityUnit;

    // Campus pickup location (e.g., "Hostel B, Room 204")
    @Column(nullable = false, length = 500)
    private String pickupLocation;

    // Optional preferred pickup date and time requested by user
    private LocalDateTime preferredPickupTime;

    // User ID of collection staff member assigned to this pickup (null if unassigned)
    private Long assignedStaffId;

    // Lifecycle status (PENDING, ASSIGNED, PICKUP_IN_PROGRESS, COLLECTED, CLOSED, CANCELLED)
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ScrapStatus status;

    // Audit timestamp when record was created
    private LocalDateTime createdAt;

    // Audit timestamp when record was last updated
    private LocalDateTime updatedAt;

    /**
     * JPA lifecycle callback executed before record INSERT.
     * Sets creation timestamps and defaults status to PENDING and quantityUnit to KG.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = ScrapStatus.PENDING;
        }
        if (this.quantityUnit == null) {
            this.quantityUnit = QuantityUnit.KG;
        }
    }

    /**
     * JPA lifecycle callback executed before record UPDATE.
     */
    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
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

    public ScrapMaterialType getMaterialType() {
        return materialType;
    }

    public void setMaterialType(ScrapMaterialType materialType) {
        this.materialType = materialType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getEstimatedQuantity() {
        return estimatedQuantity;
    }

    public void setEstimatedQuantity(BigDecimal estimatedQuantity) {
        this.estimatedQuantity = estimatedQuantity;
    }

    public QuantityUnit getQuantityUnit() {
        return quantityUnit;
    }

    public void setQuantityUnit(QuantityUnit quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public LocalDateTime getPreferredPickupTime() {
        return preferredPickupTime;
    }

    public void setPreferredPickupTime(LocalDateTime preferredPickupTime) {
        this.preferredPickupTime = preferredPickupTime;
    }

    public Long getAssignedStaffId() {
        return assignedStaffId;
    }

    public void setAssignedStaffId(Long assignedStaffId) {
        this.assignedStaffId = assignedStaffId;
    }

    public ScrapStatus getStatus() {
        return status;
    }

    public void setStatus(ScrapStatus status) {
        this.status = status;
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
