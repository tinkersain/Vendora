package com.vendora.marketplace.entity;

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
 * MARKETPLACE LISTING JPA ENTITY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Maps to MySQL database table 'listings'. Represents an item offered for sale
 * by a student on the campus marketplace.
 *
 * KEY FIELDS:
 * - title & description: Item marketing details.
 * - price & quantity: Financial and inventory constraints.
 * - category & condition: Domain classifications.
 * - status: AVAILABLE, RESERVED, SOLD, REMOVED.
 * - sellerId: Student seller ID.
 * - imageUrl: Optional hosted image URL for the item.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations supported for IDEs with Lombok agent.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "listings")
public class Listing {

    // Database auto-increment primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Listing headline title
    @Column(nullable = false, length = 200)
    private String title;

    // Detailed item description
    @Column(columnDefinition = "TEXT")
    private String description;

    // Price in currency units with 2 decimal precision
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    // Current available stock count
    @Column(nullable = false)
    private Integer quantity;

    // Item category classification
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 100)
    private ListingCategory category;

    // Condition classification (escaped with backticks because 'condition' is a SQL keyword)
    @Enumerated(EnumType.STRING)
    @Column(name = "`condition`", nullable = false, length = 50)
    private ListingCondition condition;

    // Operational lifecycle status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ListingStatus status;

    // User ID of the student seller offering the item
    @Column(nullable = false)
    private Long sellerId;

    // Optional URL pointing to hosted image file
    @Column(length = 500)
    private String imageUrl;

    // Record creation timestamp
    private LocalDateTime createdAt;

    // Record last update timestamp
    private LocalDateTime updatedAt;

    /**
     * JPA lifecycle hook executed before record INSERT.
     * Sets creation timestamps and defaults status to AVAILABLE and quantity to 1.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = ListingStatus.AVAILABLE;
        }
        if (this.quantity == null || this.quantity <= 0) {
            this.quantity = 1;
        }
    }

    /**
     * JPA lifecycle hook executed before record UPDATE.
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public ListingCategory getCategory() {
        return category;
    }

    public void setCategory(ListingCategory category) {
        this.category = category;
    }

    public ListingCondition getCondition() {
        return condition;
    }

    public void setCondition(ListingCondition condition) {
        this.condition = condition;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public void setStatus(ListingStatus status) {
        this.status = status;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
