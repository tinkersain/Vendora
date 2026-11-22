package com.vendora.scrap.entity;

/**
 * ============================================================================
 * SCRAP MATERIAL TYPE ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Classifies recyclable scrap items into categories for proper recycling
 * sorting, vehicle allocation, and warehouse segregation.
 * ============================================================================
 */
public enum ScrapMaterialType {
    // Waste paper, notebooks, textbooks, exam sheets, shredded documents
    PAPER,

    // Plastic bottles, containers, sheets, packaging material
    PLASTIC,

    // Electronic waste: old circuit boards, cables, phone chargers, mice, keyboards
    E_WASTE,

    // Metal scraps, aluminium cans, iron rods, copper wire, fixtures
    METAL,

    // Corrugated cartons, shipping boxes, packaging board
    CARDBOARD,

    // Glass bottles, laboratory glassware, containers
    GLASS,

    // Old clothing, bedsheets, curtains, textile scraps
    CLOTH,

    // Mixed recyclable items of multiple categories
    MIXED,

    // Unclassified or special recyclable scrap
    OTHER
}
