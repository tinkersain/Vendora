package com.vendora.helpdesk.entity;

/**
 * ============================================================================
 * TICKET PRIORITY ENUM
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Defines the urgency level of a maintenance ticket to prioritize technician
 * scheduling and SLA management.
 * ============================================================================
 */
public enum TicketPriority {
    // Minor cosmetic or low-impact issues (e.g. loose door handle)
    LOW,

    // Standard issues that need resolution within standard turnaround time
    MEDIUM,

    // High impact issues affecting classroom or lab activities
    HIGH,

    // Critical emergency issues requiring immediate intervention (e.g. electrical hazard, water flooding)
    URGENT
}
