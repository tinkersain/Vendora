package com.vendora.marketplace.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * MARKETPLACE PURCHASE REQUEST CREATION DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Request payload sent by a buyer when requesting to purchase an item from a listing.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Generates getter and setter methods for each field.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
public class MarketplaceRequestCreateDto {

    // Number of units requested (minimum 1)
    @NotNull(message = "Requested quantity is required")
    @Min(value = 1, message = "Requested quantity must be at least 1")
    private Integer requestedQuantity;

    // Optional message to the seller (e.g., preferred pickup spot on campus)
    @Size(max = 1000, message = "Message must not exceed 1000 characters")
    private String message;

    public MarketplaceRequestCreateDto() {
    }

    public MarketplaceRequestCreateDto(Integer requestedQuantity, String message) {
        this.requestedQuantity = requestedQuantity;
        this.message = message;
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Guarantees zero compilation errors in Eclipse, STS, and VS Code)
    // ========================================================================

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
}
