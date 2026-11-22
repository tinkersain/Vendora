package com.vendora.payment.entity;

/**
 * =========================================================================================
 * PAYMENT STATUS ENUMERATION (STATE MACHINE)
 * =========================================================================================
 * 
 * Purpose:
 * Represents the lifecycle stages of a financial transaction.
 * 
 * State Transitions Enforced by PaymentService:
 * - PENDING: Initial state when transaction reference is generated.
 *   |--> SUCCESS: Payment confirmed by simulated gateway/buyer.
 *   |--> FAILED: Payment aborted, timed out, or rejected.
 * - SUCCESS:
 *   |--> REFUNDED: Disputed or cancelled transaction reversed by admin.
 * 
 * Any other transition (e.g., FAILED -> SUCCESS, or SUCCESS -> FAILED) is strictly forbidden.
 */
public enum PaymentStatus {
    PENDING,
    SUCCESS,
    FAILED,
    REFUNDED
}
