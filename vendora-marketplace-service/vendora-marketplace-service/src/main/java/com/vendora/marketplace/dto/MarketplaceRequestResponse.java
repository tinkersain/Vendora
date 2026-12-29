package com.vendora.marketplace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vendora.marketplace.entity.MarketplaceRequestStatus;

import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * MARKETPLACE PURCHASE REQUEST RESPONSE DTO
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Response object returned when retrieving purchase requests.
 * 
 * Concepts for Beginners:
 * - @Getter / @Setter: Generates getter and setter methods for each field.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
public class MarketplaceRequestResponse {

    private Long id;
    private Long listingId;
    private Long buyerId;
    private Integer requestedQuantity;
    private String message;
    private MarketplaceRequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Listing details for the buyer's list. They are null when the listing was deleted.
    private String listingTitle;
    private BigDecimal listingPrice;
    private Long sellerId;

    public MarketplaceRequestResponse() {
    }

    public MarketplaceRequestResponse(Long id, Long listingId, Long buyerId, Integer requestedQuantity,
            String message, MarketplaceRequestStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.listingId = listingId;
        this.buyerId = buyerId;
        this.requestedQuantity = requestedQuantity;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getListingTitle() {
        return listingTitle;
    }

    public void setListingTitle(String listingTitle) {
        this.listingTitle = listingTitle;
    }

    public BigDecimal getListingPrice() {
        return listingPrice;
    }

    public void setListingPrice(BigDecimal listingPrice) {
        this.listingPrice = listingPrice;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }
}
