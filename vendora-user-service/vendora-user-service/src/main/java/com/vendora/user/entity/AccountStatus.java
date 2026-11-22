package com.vendora.user.entity;

/**
 * ============================================================================
 * ACCOUNT STATUS ENUMERATION
 * ============================================================================
 * Defines user account lifecycle states within the Vendora campus ecosystem:
 * - ACTIVE: Account is verified and permitted full platform access.
 * - INACTIVE: Account is pending verification or temporarily disabled.
 * - SUSPENDED: Account is suspended by administrators for policy violations.
 * ============================================================================
 */
public enum AccountStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}
