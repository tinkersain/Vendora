package com.vendora.helpdesk.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.helpdesk.entity.Ticket;
import com.vendora.helpdesk.entity.TicketCategory;
import com.vendora.helpdesk.entity.TicketStatus;

/**
 * ============================================================================
 * TICKET SPRING DATA JPA REPOSITORY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Data access abstraction layer for 'helpdesk_tickets' table. Spring Data JPA
 * generates runtime SQL implementations based on method naming conventions.
 *
 * METHODS:
 * - findAllByOrderByCreatedAtDesc: Fetch all tickets ordered by newest first.
 * - findByUserIdOrderByCreatedAtDesc: Fetch user's tickets ordered by newest first.
 * - findByAssignedStaffIdOrderByCreatedAtDesc: Fetch tickets assigned to a technician.
 * - findByStatusOrderByCreatedAtDesc: Filter by lifecycle status.
 * - findByCategoryOrderByCreatedAtDesc: Filter by problem category.
 * - findByTicketNumber: Retrieve ticket by unique public ticket number.
 * ============================================================================
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Retrieve all campus tickets in reverse chronological order
    List<Ticket> findAllByOrderByCreatedAtDesc();

    // Retrieve tickets created by a specific student
    List<Ticket> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Retrieve tickets assigned to a specific technician
    List<Ticket> findByAssignedStaffIdOrderByCreatedAtDesc(Long assignedStaffId);

    // Filter tickets by current lifecycle status
    List<Ticket> findByStatusOrderByCreatedAtDesc(TicketStatus status);

    // Filter tickets by issue category
    List<Ticket> findByCategoryOrderByCreatedAtDesc(TicketCategory category);

    // Locate ticket by unique code (e.g. HD-A1B2C3D4)
    Optional<Ticket> findByTicketNumber(String ticketNumber);
}
