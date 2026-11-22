package com.vendora.marketplace.entity;

/**
 * ============================================================================
 * MARKETPLACE REQUEST STATUS ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Tracks the approval state of a buyer's purchase request for a listing.
 *
 * STATES:
 * - PENDING: Buyer submitted request; awaiting seller review.
 * - ACCEPTED: Seller agreed to sell; listing inventory is decremented.
 * - REJECTED: Seller declined the request.
 * - CANCELLED: Buyer withdrew request before seller decision.
 * ============================================================================
 */
public enum MarketplaceRequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    CANCELLED
}
