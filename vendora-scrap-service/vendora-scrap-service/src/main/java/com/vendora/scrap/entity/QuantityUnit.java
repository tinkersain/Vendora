package com.vendora.scrap.entity;

/**
 * ============================================================================
 * QUANTITY UNIT ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Defines the standard units of measurement for estimating scrap materials.
 * ============================================================================
 */
public enum QuantityUnit {
    // Weight measured in kilograms
    KG,

    // Count measured in individual item units (e.g., monitor, battery)
    PIECES,

    // Volume measured in full garbage/recycling bags
    BAGS,

    // Volume measured in packed cardboard boxes
    BOXES
}
