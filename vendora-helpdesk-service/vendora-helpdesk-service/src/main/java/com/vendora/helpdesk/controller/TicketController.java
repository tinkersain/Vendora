package com.vendora.helpdesk.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vendora.helpdesk.dto.CommentCreateRequest;
import com.vendora.helpdesk.dto.CommentResponse;
import com.vendora.helpdesk.dto.TicketAssignRequest;
import com.vendora.helpdesk.dto.TicketCreateRequest;
import com.vendora.helpdesk.dto.TicketResponse;
import com.vendora.helpdesk.dto.TicketStatusUpdateRequest;
import com.vendora.helpdesk.entity.TicketCategory;
import com.vendora.helpdesk.entity.TicketStatus;
import com.vendora.helpdesk.service.TicketService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * ============================================================================
 * HELPDESK TICKET REST CONTROLLER
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Exposes RESTful HTTP endpoints under `/api/helpdesk/tickets` for campus
 * facility maintenance requests, technician assignment, status tracking,
 * and discussion comments.
 *
 * AUTHENTICATION & HEADERS:
 * - Reads `X-User-Id` and `X-User-Role` injected by the Vendora API Gateway
 *   after validating the client's JWT token.
 * ============================================================================
 */
@RestController
@RequestMapping("/api/helpdesk/tickets")
@Tag(name = "Helpdesk Ticket Controller", description = "Campus facility and maintenance ticketing system")
public class TicketController {

    private final TicketService ticketService;

    // Constructor injection of service dependency
    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /**
     * POST /api/helpdesk/tickets
     * Submits a new maintenance issue (electrical, plumbing, wifi, lab gear, etc.).
     *
     * @param request Validated ticket creation DTO
     * @param currentUserId Injected user ID from gateway header
     * @return 201 CREATED with the newly created ticket response
     */
    @PostMapping
    @Operation(summary = "Create a new helpdesk ticket", description = "Student or staff submits an issue for lab, electrical, wifi, etc.")
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody TicketCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId) {

        TicketResponse response = ticketService.createTicket(currentUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/helpdesk/tickets/my
     * Retrieves all tickets created by the logged-in student or faculty member.
     *
     * @param currentUserId Injected user ID from gateway header
     * @return 200 OK with list of user's tickets
     */
    @GetMapping("/my")
    @Operation(summary = "Get all tickets submitted by the logged-in user", description = "Returns active and past tickets raised by current user")
    public ResponseEntity<List<TicketResponse>> getMyTickets(
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId) {

        List<TicketResponse> responses = ticketService.getMyTickets(currentUserId);
        return ResponseEntity.ok(responses);
    }

    /**
     * GET /api/helpdesk/tickets
     * Administrative endpoint to list and filter all campus tickets (staff/admin only).
     *
     * @param status Optional filter by lifecycle status
     * @param category Optional filter by domain category
     * @param staffId Optional filter by assigned technician ID
     * @param role Injected user role from gateway header
     * @return 200 OK with list of matching tickets
     */
    @GetMapping
    @Operation(summary = "Get all tickets with optional filtering", description = "Staff or Admin access only. Filter by status, category, or staff ID")
    public ResponseEntity<List<TicketResponse>> getAllTickets(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketCategory category,
            @RequestParam(required = false) Long staffId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        List<TicketResponse> responses = ticketService.getAllTickets(status, category, staffId, role);
        return ResponseEntity.ok(responses);
    }

    /**
     * GET /api/helpdesk/tickets/{id}
     * Retrieves full ticket details for a specific ticket.
     *
     * @param id Ticket database primary key
     * @param currentUserId Injected user ID
     * @param role Injected user role
     * @return 200 OK with ticket details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get details of a specific ticket by ID", description = "Accessible by ticket owner, assigned staff, or Admin")
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        TicketResponse response = ticketService.getTicketById(id, currentUserId, role);
        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/helpdesk/tickets/{id}/assign
     * Allocates a maintenance technician to handle the ticket.
     *
     * @param id Ticket database primary key
     * @param request Validated assignment DTO containing staff user ID
     * @param currentUserId Injected user ID of assigner
     * @param role Injected user role
     * @return 200 OK with updated ticket details
     */
    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign maintenance staff member to ticket", description = "Staff or Admin only. Transitions OPEN tickets to ASSIGNED")
    public ResponseEntity<TicketResponse> assignStaff(
            @PathVariable Long id,
            @Valid @RequestBody TicketAssignRequest request,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        TicketResponse response = ticketService.assignStaff(id, request, currentUserId, role);
        return ResponseEntity.ok(response);
    }

    /**
     * PATCH /api/helpdesk/tickets/{id}/status
     * Transitions ticket between lifecycle states (e.g. IN_PROGRESS -> RESOLVED).
     *
     * @param id Ticket database primary key
     * @param request Validated status transition payload
     * @param currentUserId Injected user ID
     * @param role Injected user role
     * @return 200 OK with updated ticket details
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update ticket lifecycle status", description = "Transitions between OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, CANCELLED")
    public ResponseEntity<TicketResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TicketStatusUpdateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        TicketResponse response = ticketService.updateStatus(id, request, currentUserId, role);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/helpdesk/tickets/{id}/cancel
     * Allows ticket owner or admin to cancel an open/assigned ticket.
     *
     * @param id Ticket database primary key
     * @param currentUserId Injected user ID
     * @param role Injected user role
     * @return 200 OK with cancelled ticket response
     */
    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a ticket", description = "Allowed for ticket owner (if OPEN/ASSIGNED) or Admin")
    public ResponseEntity<TicketResponse> cancelTicket(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        TicketResponse response = ticketService.cancelTicket(id, currentUserId, role);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/helpdesk/tickets/{id}/comments
     * Appends a comment or internal technician note to a ticket thread.
     *
     * @param id Ticket database primary key
     * @param request Validated comment body and internal flag
     * @param currentUserId Injected author user ID
     * @param role Injected author role
     * @return 201 CREATED with comment response
     */
    @PostMapping("/{id}/comments")
    @Operation(summary = "Add a comment or update note to a ticket", description = "Add messages. Staff can set isInternalNote=true for private notes")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        CommentResponse response = ticketService.addComment(id, request, currentUserId, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/helpdesk/tickets/{id}/comments
     * Retrieves discussion thread comments (internal notes hidden from regular students).
     *
     * @param id Ticket database primary key
     * @param currentUserId Injected requester ID
     * @param role Injected requester role
     * @return 200 OK with list of visible comments
     */
    @GetMapping("/{id}/comments")
    @Operation(summary = "Get comments history and notes for a ticket", description = "Retrieves notes. Internal notes hidden from non-staff students")
    public ResponseEntity<List<CommentResponse>> getComments(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) @Parameter(hidden = true) Long currentUserId,
            @RequestHeader(value = "X-User-Role", required = false) @Parameter(hidden = true) String role) {

        List<CommentResponse> responses = ticketService.getComments(id, currentUserId, role);
        return ResponseEntity.ok(responses);
    }
}
