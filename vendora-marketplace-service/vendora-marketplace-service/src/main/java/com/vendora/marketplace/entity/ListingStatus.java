package com.vendora.marketplace.entity;

/**
 * ============================================================================
 * LISTING STATUS ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Lifecycle state of a marketplace listing.
 *
 * LIFECYCLE STATES:
 * - AVAILABLE: Publicly visible and available for buyers to purchase or request.
 * - RESERVED: Buyer request accepted; pending payment or physical handoff.
 * - SOLD: Entire inventory purchased and transaction concluded.
 * - REMOVED: Listing voluntarily taken down or deleted by seller.
 * ============================================================================
 */
public enum ListingStatus {

    AVAILABLE,
    RESERVED,
    SOLD,
    REMOVED
}
