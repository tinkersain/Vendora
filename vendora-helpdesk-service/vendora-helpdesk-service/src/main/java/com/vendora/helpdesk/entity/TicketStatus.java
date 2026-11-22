package com.vendora.helpdesk.entity;

/**
 * ============================================================================
 * TICKET STATUS ENUM (LIFECYCLE STATE MACHINE)
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Represents the current stage of a maintenance ticket in its lifecycle.
 *
 * STATE TRANSITIONS:
 * - OPEN: Newly submitted by user, awaiting staff assignment or direct action.
 * - ASSIGNED: Technician has been allocated to work on the ticket.
 * - IN_PROGRESS: Technician is actively working on resolving the issue on site.
 * - RESOLVED: Work is completed by staff, awaiting confirmation/closure.
 * - CLOSED: Ticket is verified and permanently closed by student owner or admin.
 * - CANCELLED: Ticket was withdrawn before work started.
 * ============================================================================
 */
public enum TicketStatus {
    OPEN,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED,
    CANCELLED
}
