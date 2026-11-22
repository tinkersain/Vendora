package com.vendora.user.entity;

/**
 * ============================================================================
 * USER ROLE ENUMERATION
 * ============================================================================
 * Defines system authority tiers for campus users:
 * - STUDENT: Standard campus student (buys/sells listings, creates scrap/ticket requests).
 * - FACULTY: Campus teaching and research faculty.
 * - RESIDENT: Campus housing or hostel resident.
 * - ADMIN: System administrator with global platform governance capabilities.
 * - MAINTENANCE_STAFF: Campus facilities maintenance staff for ticket resolution.
 * - COLLECTION_STAFF: Campus scrap pickup staff.
 * - APP_REPRESENTATIVE: Vetted campus brand ambassador / department representative.
 * ============================================================================
 */
public enum Role {
    STUDENT,
    FACULTY,
    RESIDENT,
    ADMIN,
    MAINTENANCE_STAFF,
    COLLECTION_STAFF,
    APP_REPRESENTATIVE
}
