package com.vendora.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.vendora.payment.entity.PaymentMethod;
import com.vendora.payment.entity.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * PAYMENT RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Formatted JSON response returned to clients across all Payment API endpoints.
 * Provides complete transaction status, reference numbers, timestamps, and details.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getters and setters.
 * - @NoArgsConstructor / @AllArgsConstructor: Lombok constructors for Jackson serialization and testing.
 * - Information Hiding: Returns only clean client-facing attributes rather than exposing
 *   internal database entity or Hibernate proxies directly.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    /**
     * Unique internal ID of the payment in the Vendora database.
     */
    private Long id;

    /**
     * Human-readable unique transaction reference code (e.g. "VEN-8A19DF7B012C").
     */
    private String transactionReference;

    /**
     * Idempotency key associated with this transaction (if provided by client).
     */
    private String idempotencyKey;

    /**
     * Origin category of the transaction (LISTING, SCRAP, GENERAL).
     */
    private String referenceType;

    /**
     * Foreign entity identifier matching referenceType.
     */
    private Long referenceId;

    /**
     * User ID of the buyer who paid.
     */
    private Long buyerId;

    /**
     * User ID of the seller or recipient who received payment.
     */
    private Long sellerId;

    /**
     * Marketplace listing ID (if applicable).
     */
    private Long listingId;

    /**
     * Transaction monetary amount in INR.
     */
    private BigDecimal amount;

    /**
     * Transaction currency (e.g. "INR").
     */
    private String currency;

    /**
     * Payment channel utilized (UPI, CARD, NET_BANKING, WALLET, CASH).
     */
    private PaymentMethod paymentMethod;

    /**
     * Current status of the transaction (PENDING, SUCCESS, FAILED, REFUNDED).
     */
    private PaymentStatus paymentStatus;

    /**
     * Description or memo notes attached to the payment.
     */
    private String description;

    /**
     * Timestamp recording when the transaction was initialized.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp recording when the status or details were last modified.
     */
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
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

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
