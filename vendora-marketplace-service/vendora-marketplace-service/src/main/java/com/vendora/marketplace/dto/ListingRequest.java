package com.vendora.marketplace.dto;

import java.math.BigDecimal;

import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingCondition;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * LISTING CREATION REQUEST DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Request payload sent by a student seller to create a new item listing.
 *
 * VALIDATION RULES:
 * - title: Required string up to 200 characters.
 * - price: Required non-negative decimal.
 * - quantity: Minimum 1 unit.
 * - category & condition: Required enums.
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
public class ListingRequest {

    // Title headline
    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    // Optional detailed description
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    // Asking price
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Price must be non-negative")
    private BigDecimal price;

    // Available quantity (defaults to 1)
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity = 1;

    // Domain category
    @NotNull(message = "Category is required")
    private ListingCategory category;

    // Item physical condition
    @NotNull(message = "Condition is required")
    private ListingCondition condition;

    // Optional image URL
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl;

    // Seller ID fallback (can be overridden by authenticated gateway header)
    private Long sellerId;

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }
}
