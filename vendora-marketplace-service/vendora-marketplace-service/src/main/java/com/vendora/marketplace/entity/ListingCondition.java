package com.vendora.marketplace.entity;

/**
 * ============================================================================
 * LISTING CONDITION ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Describes physical condition grade of a pre-owned or new marketplace item.
 * ============================================================================
 */
public enum ListingCondition {

    // Brand new in original packaging, never used
    NEW,

    // Opened or barely used, with no visible signs of wear
    LIKE_NEW,

    // Minor cosmetic signs of gentle wear, fully functional
    GOOD,

    // Visible cosmetic scratches or signs of wear, fully functional
    FAIR,

    // Heavily used with noticeable wear and tear, but still operational
    USED
}
