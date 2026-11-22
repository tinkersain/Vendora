package com.vendora.marketplace.entity;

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
 * MARKETPLACE PURCHASE REQUEST JPA ENTITY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Maps to MySQL database table 'marketplace_requests'. Represents a buyer's
 * formal request to purchase an item from a seller's listing.
 *
 * KEY FIELDS:
 * - listingId: Target listing being requested.
 * - buyerId: Student making the purchase request.
 * - requestedQuantity: Number of units requested.
 * - message: Optional note from buyer to seller.
 * - status: PENDING, ACCEPTED, REJECTED, CANCELLED.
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
@Table(name = "marketplace_requests")
public class MarketplaceRequest {

    // Database auto-increment primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Associated listing foreign key reference
    @Column(nullable = false)
    private Long listingId;

    // Student buyer user ID
    @Column(nullable = false)
    private Long buyerId;

    // Number of units requested
    @Column(nullable = false)
    private Integer requestedQuantity;

    // Optional message to seller
    @Column(columnDefinition = "TEXT")
    private String message;

    // Current approval status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MarketplaceRequestStatus status;

    // Creation timestamp
    private LocalDateTime createdAt;

    // Last update timestamp
    private LocalDateTime updatedAt;

    /**
     * JPA lifecycle callback executed before record INSERT.
     * Sets creation timestamps and defaults status to PENDING and quantity to 1.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = MarketplaceRequestStatus.PENDING;
        }
        if (this.requestedQuantity == null || this.requestedQuantity <= 0) {
            this.requestedQuantity = 1;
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

    public Long getListingId() {
        return listingId;
    }

    public void setListingId(Long listingId) {
        this.listingId = listingId;
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public Integer getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(Integer requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public MarketplaceRequestStatus getStatus() {
        return status;
    }

    public void setStatus(MarketplaceRequestStatus status) {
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
