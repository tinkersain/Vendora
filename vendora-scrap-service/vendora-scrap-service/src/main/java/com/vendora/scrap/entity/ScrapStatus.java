package com.vendora.scrap.entity;

/**
 * ============================================================================
 * SCRAP STATUS ENUM (LIFECYCLE STATE MACHINE)
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Tracks the operational progress of a scrap pickup request from creation
 * through collection to final closure.
 *
 * VALID STATE FLOW:
 * 1. PENDING: User created request; awaiting admin assignment of collection staff.
 * 2. ASSIGNED: Staff assigned to collect materials.
 * 3. PICKUP_IN_PROGRESS: Staff has arrived at campus pickup point or is in transit.
 * 4. COLLECTED: Materials collected, weighed, and verified on site.
 * 5. CLOSED: Materials deposited into recycling hub; transaction fully finalized.
 * 6. CANCELLED: Request cancelled by student owner before collection dispatch.
 * ============================================================================
 */
public enum ScrapStatus {
    PENDING,
    ASSIGNED,
    PICKUP_IN_PROGRESS,
    COLLECTED,
    CLOSED,
    CANCELLED
}
