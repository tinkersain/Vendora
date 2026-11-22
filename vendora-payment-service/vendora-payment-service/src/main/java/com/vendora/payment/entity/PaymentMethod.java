package com.vendora.payment.entity;

/**
 * =========================================================================================
 * PAYMENT METHOD ENUMERATION
 * =========================================================================================
 * 
 * Purpose:
 * Defines the supported payment instruments available to campus students and staff on Vendora.
 * 
 * Supported Methods:
 * - UPI: Unified Payments Interface (Google Pay, PhonePe, Paytm, BHIM) - primary campus method.
 * - CARD: Credit or Debit cards.
 * - NET_BANKING: Direct bank transfers.
 * - WALLET: Digital campus or third-party wallets.
 * - CASH: Cash on delivery / physical campus handover.
 */
public enum PaymentMethod {
    UPI,
    CARD,
    NET_BANKING,
    WALLET,
    CASH
}
