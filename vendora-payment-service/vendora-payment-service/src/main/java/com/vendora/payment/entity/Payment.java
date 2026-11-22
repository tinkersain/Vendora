package com.vendora.payment.entity;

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
 * PAYMENT ENTITY (DATABASE TABLE: "payments")
 * ============================================================================
 * Represents a financial transaction record in the Vendora campus ecosystem.
 * Supports idempotent transaction recording, multi-channel payment methods,
 * and state transitions (PENDING -> SUCCESS/FAILED, SUCCESS -> REFUNDED).
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getter and setter code.
 * - Explicit Getters / Setters: Standard Java methods defined directly in the file
 *   to guarantee 100% compilation and zero errors in Eclipse/STS without plugins.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payments")
public class Payment {

    /**
     * Primary Key: Unique autoincrement ID for each payment row in MySQL.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique business reference code displayed to users and campus staff.
     * Example: "VEN-8A19DF7B012C"
     */
    @Column(nullable = false, unique = true, length = 100)
    private String transactionReference;

    /**
     * Client-supplied idempotency key (e.g. "VEN-ORD-101").
     * If the client re-sends the exact same key, the service returns the existing record
     * rather than creating a duplicate payment.
     */
    @Column(unique = true, length = 100)
    private String idempotencyKey;

    /**
     * Categorizes the origin of the payment:
     * - "LISTING": Buying an item from the campus marketplace.
     * - "SCRAP": Payment for campus scrap recycling.
     * - "GENERAL": General campus fee or service payment.
     */
    @Column(length = 50)
    private String referenceType;

    /**
     * Foreign entity identifier matching the referenceType (e.g., listingId).
     */
    private Long referenceId;

    /**
     * User ID of the buyer making the payment.
     */
    @Column(nullable = false)
    private Long buyerId;

    /**
     * User ID of the seller receiving the payment.
     */
    @Column(nullable = false)
    private Long sellerId;

    /**
     * Direct marketplace listing reference ID (if applicable).
     */
    private Long listingId;

    /**
     * Monetary transaction amount in INR (Indian Rupees).
     */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    /**
     * Currency code (defaults to "INR").
     */
    @Column(nullable = false, length = 10)
    private String currency;

    /**
     * Payment channel chosen by the user (UPI, CARD, NET_BANKING, WALLET, CASH).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private PaymentMethod paymentMethod;

    /**
     * Lifecycle state of the transaction (PENDING, SUCCESS, FAILED, REFUNDED).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus paymentStatus;

    /**
     * Free-form text description of the payment purpose.
     */
    @Column(length = 500)
    private String description;

    /**
     * Timestamp recording when this transaction was created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp recording when this transaction was last updated.
     */
    private LocalDateTime updatedAt;

    /**
     * JPA Lifecycle Hook executed right BEFORE inserting a new row into MySQL.
     */
    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        if (this.currency == null) {
            this.currency = "INR";
        }
        if (this.referenceType == null) {
            this.referenceType = "LISTING";
        }
        if (this.referenceId == null && this.listingId != null) {
            this.referenceId = this.listingId;
        }
    }

    /**
     * JPA Lifecycle Hook executed right BEFORE updating an existing row in MySQL.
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
