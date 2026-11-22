package com.vendora.helpdesk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.helpdesk.entity.TicketComment;

/**
 * ============================================================================
 * TICKET COMMENT SPRING DATA JPA REPOSITORY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Data access layer for 'ticket_comments' table.
 *
 * METHODS:
 * - findByTicketIdOrderByCreatedAtAsc: Retrieves full comment history including
 *   internal notes (used by maintenance staff and administrators).
 * - findByTicketIdAndIsInternalNoteFalseOrderByCreatedAtAsc: Retrieves only
 *   public messages (used when responding to student owners).
 * - countByTicketId: Counts number of comments on a ticket for response badges.
 * ============================================================================
 */
@Repository
public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

    // Fetch all comments (both public and internal notes) chronologically
    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    // Fetch only non-internal (public) comments chronologically for student view
    List<TicketComment> findByTicketIdAndIsInternalNoteFalseOrderByCreatedAtAsc(Long ticketId);

    // Return the total count of comments for a given ticket
    int countByTicketId(Long ticketId);
}
