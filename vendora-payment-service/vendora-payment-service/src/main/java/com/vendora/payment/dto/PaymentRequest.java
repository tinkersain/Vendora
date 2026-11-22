package com.vendora.payment.dto;

import java.math.BigDecimal;

import com.vendora.payment.entity.PaymentMethod;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * PAYMENT REQUEST DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Carries incoming payload data when creating or simulating a new payment.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating manual getters and setters.
 * - @NoArgsConstructor / @AllArgsConstructor: Lombok constructors for Jackson serialization and testing.
 * - DTO: Decouples the API contract from the internal database entity.
 * - Jakarta Validation (@NotNull, @DecimalMin, @Size): Enforces business input constraints
 *   before controller logic executes.
 * - Swagger / OpenAPI Annotations (@Schema): Documents API fields for Swagger UI.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    /**
     * User ID of the buyer. Injected automatically by API Gateway token headers.
     */
    @Schema(hidden = true)
    private Long buyerId;

    /**
     * User ID of the seller or recipient receiving funds.
     */
    @NotNull(message = "Seller ID is required")
    @Schema(description = "User ID of the seller or recipient", example = "4")
    private Long sellerId;

    /**
     * Optional ID of the campus marketplace listing being purchased.
     */
    @Schema(description = "ID of the marketplace listing being purchased (optional)", example = "1")
    private Long listingId;

    /**
     * Type of transaction reference (e.g., "LISTING", "SCRAP", "GENERAL").
     */
    @Schema(description = "Type of reference (e.g. LISTING, SCRAP, FEE)", example = "LISTING")
    private String referenceType;

    /**
     * Foreign entity reference ID matching the referenceType.
     */
    @Schema(description = "ID of reference entity", example = "1")
    private Long referenceId;

    /**
     * Client-supplied idempotency key to prevent accidental duplicate charges.
     */
    @Size(max = 100, message = "Idempotency key cannot exceed 100 characters")
    @Schema(description = "Client-provided idempotency key", example = "VEN-ORD-101")
    private String idempotencyKey;

    /**
     * Payment monetary amount. Must be greater than or equal to 1.00 INR.
     */
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1.0", message = "Amount must be at least 1.00 INR")
    @Schema(description = "Monetary amount in INR", example = "450.00")
    private BigDecimal amount;

    /**
     * Currency code (e.g. "INR").
     */
    @Schema(description = "Currency code", example = "INR", defaultValue = "INR")
    private String currency;

    /**
     * Payment channel / method (UPI, CARD, NET_BANKING, WALLET, CASH).
     */
    @NotNull(message = "Payment method is required")
    @Schema(description = "Payment method", example = "UPI")
    private PaymentMethod paymentMethod;

    /**
     * Optional note or description for this payment.
     */
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Schema(description = "Payment description or order note", example = "Payment for Semester 4 Algorithm Textbook")
    private String description;

    public Long getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(Long buyerId) {
        this.buyerId = buyerId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public Long getListingId() {
        return listingId;
    }

    public void setListingId(Long listingId) {
        this.listingId = listingId;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Long referenceId) {
        this.referenceId = referenceId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
