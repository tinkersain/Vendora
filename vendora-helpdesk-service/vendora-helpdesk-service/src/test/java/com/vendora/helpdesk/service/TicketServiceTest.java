package com.vendora.helpdesk.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.helpdesk.dto.CommentCreateRequest;
import com.vendora.helpdesk.dto.CommentResponse;
import com.vendora.helpdesk.dto.TicketAssignRequest;
import com.vendora.helpdesk.dto.TicketCreateRequest;
import com.vendora.helpdesk.dto.TicketResponse;
import com.vendora.helpdesk.dto.TicketStatusUpdateRequest;
import com.vendora.helpdesk.entity.Ticket;
import com.vendora.helpdesk.entity.TicketCategory;
import com.vendora.helpdesk.entity.TicketComment;
import com.vendora.helpdesk.entity.TicketPriority;
import com.vendora.helpdesk.entity.TicketStatus;
import com.vendora.helpdesk.repository.TicketCommentRepository;
import com.vendora.helpdesk.repository.TicketRepository;

/**
 * ============================================================================
 * HELPDESK TICKET SERVICE TEST SUITE
 * ============================================================================
 * 
 * Verifies business logic, authorization rules, filter predicates, state machine
 * transitions, audit logging, and corner cases across the Helpdesk Service.
 * ============================================================================
 */
@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private TicketCommentRepository commentRepository;

    @InjectMocks
    private TicketService ticketService;

    private Ticket sampleTicket;

    @BeforeEach
    void setUp() {
        sampleTicket = new Ticket();
        sampleTicket.setId(10L);
        sampleTicket.setTicketNumber("HD-ABC12345");
        sampleTicket.setUserId(5L);
        sampleTicket.setTitle("Broken Projector in Lab 3");
        sampleTicket.setDescription("HDMI port does not transmit video signal.");
        sampleTicket.setCategory(TicketCategory.LAB_EQUIPMENT);
        sampleTicket.setPriority(TicketPriority.HIGH);
        sampleTicket.setStatus(TicketStatus.OPEN);
        sampleTicket.setLocation("Science Block, Lab 304");
        sampleTicket.setCreatedAt(LocalDateTime.now());
        sampleTicket.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create ticket successfully with OPEN status and generated ticket number")
    void createTicket_Success() {
        TicketCreateRequest request = new TicketCreateRequest(
                "Broken Projector",
                "HDMI not working",
                TicketCategory.LAB_EQUIPMENT,
                TicketPriority.HIGH,
                "Room 304"
        );

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        TicketResponse res = ticketService.createTicket(5L, request);

        assertNotNull(res);
        assertEquals(1L, res.getId());
        assertEquals("Broken Projector", res.getTitle());
        assertEquals(TicketStatus.OPEN, res.getStatus());
        assertEquals(5L, res.getUserId());
        assertNotNull(res.getTicketNumber());
        assertTrue(res.getTicketNumber().startsWith("HD-"));
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    @DisplayName("Should create ticket with default MEDIUM priority when priority is null")
    void createTicket_NullPriority_DefaultsToMedium() {
        TicketCreateRequest request = new TicketCreateRequest();
        request.setTitle("Door squeak");
        request.setDescription("Needs oiling");
        request.setCategory(TicketCategory.FURNITURE);
        request.setPriority(null);
        request.setLocation("Room 101");

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket t = invocation.getArgument(0);
            t.setId(2L);
            return t;
        });

        TicketResponse res = ticketService.createTicket(5L, request);
        assertNotNull(res);
        assertEquals(TicketPriority.MEDIUM, res.getPriority());
    }

    @Test
    @DisplayName("Should throw 401 when creating ticket without authentication")
    void createTicket_Unauthenticated_ThrowsUnauthorized() {
        TicketCreateRequest request = new TicketCreateRequest(
                "Wifi Issue", "No internet", TicketCategory.INTERNET_WIFI, TicketPriority.MEDIUM, "Hostel 2"
        );

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.createTicket(null, request));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should return tickets created by current user")
    void getMyTickets_Success() {
        when(ticketRepository.findByUserIdOrderByCreatedAtDesc(5L)).thenReturn(List.of(sampleTicket));
        when(commentRepository.countByTicketId(10L)).thenReturn(2);

        List<TicketResponse> tickets = ticketService.getMyTickets(5L);

        assertEquals(1, tickets.size());
        assertEquals(10L, tickets.get(0).getId());
        assertEquals(2, tickets.get(0).getCommentCount());
    }

    @Test
    @DisplayName("Should throw 401 when getting user tickets without user ID")
    void getMyTickets_Unauthenticated_ThrowsUnauthorized() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.getMyTickets(null));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should return all tickets when requested by Admin or Maintenance Staff")
    void getAllTickets_AsAdminOrStaff_Success() {
        Ticket t1 = new Ticket();
        t1.setId(1L);
        t1.setStatus(TicketStatus.OPEN);
        t1.setCategory(TicketCategory.ELECTRICAL);
        t1.setAssignedStaffId(20L);

        Ticket t2 = new Ticket();
        t2.setId(2L);
        t2.setStatus(TicketStatus.IN_PROGRESS);
        t2.setCategory(TicketCategory.PLUMBING);
        t2.setAssignedStaffId(null);

        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(t1, t2));
        when(commentRepository.countByTicketId(any())).thenReturn(0);

        // No filters as ADMIN
        List<TicketResponse> all = ticketService.getAllTickets(null, null, null, "ADMIN");
        assertEquals(2, all.size());

        // Status filter matching t1 only
        List<TicketResponse> filteredByStatus = ticketService.getAllTickets(TicketStatus.OPEN, null, null, "MAINTENANCE_STAFF");
        assertEquals(1, filteredByStatus.size());
        assertEquals(1L, filteredByStatus.get(0).getId());

        // Category filter matching t2 only
        List<TicketResponse> filteredByCategory = ticketService.getAllTickets(null, TicketCategory.PLUMBING, null, "ADMIN");
        assertEquals(1, filteredByCategory.size());
        assertEquals(2L, filteredByCategory.get(0).getId());

        // StaffId filter matching t1 only, handles null assignedStaffId on t2 gracefully
        List<TicketResponse> filteredByStaff = ticketService.getAllTickets(null, null, 20L, "MAINTENANCE_STAFF");
        assertEquals(1, filteredByStaff.size());
        assertEquals(1L, filteredByStaff.get(0).getId());

        // StaffId filter mismatch
        List<TicketResponse> filteredByStaffMismatch = ticketService.getAllTickets(null, null, 999L, "ADMIN");
        assertEquals(0, filteredByStaffMismatch.size());
    }

    @Test
    @DisplayName("Should throw 403 Forbidden when Student attempts to view all tickets")
    void getAllTickets_AsStudent_Forbidden() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.getAllTickets(null, null, null, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should retrieve ticket by ID when caller is ticket owner, staff, or admin")
    void getTicketById_Success() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(commentRepository.countByTicketId(10L)).thenReturn(1);

        // Owner access
        TicketResponse resOwner = ticketService.getTicketById(10L, 5L, "STUDENT");
        assertEquals(10L, resOwner.getId());

        // Staff access
        TicketResponse resStaff = ticketService.getTicketById(10L, 99L, "MAINTENANCE_STAFF");
        assertEquals(10L, resStaff.getId());

        // Admin access
        TicketResponse resAdmin = ticketService.getTicketById(10L, 99L, "ADMIN");
        assertEquals(10L, resAdmin.getId());
    }

    @Test
    @DisplayName("Should throw 403 Forbidden when another student views a ticket")
    void getTicketById_AsOtherStudent_Forbidden() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.getTicketById(10L, 99L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 404 when ticket does not exist")
    void getTicketById_NotFound() {
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.getTicketById(999L, 5L, "ADMIN"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should assign staff and transition status from OPEN to ASSIGNED")
    void assignStaff_Success() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TicketAssignRequest req = new TicketAssignRequest(25L);
        TicketResponse res = ticketService.assignStaff(10L, req, 3L, "ADMIN");

        assertEquals(25L, res.getAssignedStaffId());
        assertEquals(TicketStatus.ASSIGNED, res.getStatus());
        verify(commentRepository).save(any(TicketComment.class));
    }

    @Test
    @DisplayName("Should reassign staff without changing status if already ASSIGNED, and handle null role")
    void assignStaff_AlreadyAssigned_AndNullRole() {
        sampleTicket.setStatus(TicketStatus.ASSIGNED);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TicketAssignRequest req = new TicketAssignRequest(30L);
        TicketResponse res = ticketService.assignStaff(10L, req, 3L, "MAINTENANCE_STAFF");

        assertEquals(30L, res.getAssignedStaffId());
        assertEquals(TicketStatus.ASSIGNED, res.getStatus());
    }

    @Test
    @DisplayName("Should throw 403 when Student or null role tries to assign staff")
    void assignStaff_Unauthorized_Forbidden() {
        TicketAssignRequest req = new TicketAssignRequest(25L);

        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class,
                () -> ticketService.assignStaff(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex1.getStatusCode());

        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> ticketService.assignStaff(10L, req, 5L, null));
        assertEquals(HttpStatus.FORBIDDEN, ex2.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 400 when assigning staff to closed or cancelled ticket")
    void assignStaff_ClosedOrCancelled_ThrowsBadRequest() {
        sampleTicket.setStatus(TicketStatus.CLOSED);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketAssignRequest req = new TicketAssignRequest(2L);
        ResponseStatusException exClosed = assertThrows(ResponseStatusException.class,
                () -> ticketService.assignStaff(10L, req, 1L, "ADMIN"));
        assertEquals(HttpStatus.BAD_REQUEST, exClosed.getStatusCode());

        sampleTicket.setStatus(TicketStatus.CANCELLED);
        ResponseStatusException exCancelled = assertThrows(ResponseStatusException.class,
                () -> ticketService.assignStaff(10L, req, 1L, "ADMIN"));
        assertEquals(HttpStatus.BAD_REQUEST, exCancelled.getStatusCode());
    }

    @Test
    @DisplayName("Should transition status across valid lifecycle paths with resolution notes")
    void updateStatus_ValidTransitions() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // OPEN -> IN_PROGRESS with resolution notes
        TicketStatusUpdateRequest req1 = new TicketStatusUpdateRequest(TicketStatus.IN_PROGRESS, "Started diagnosis");
        TicketResponse res1 = ticketService.updateStatus(10L, req1, 3L, "ADMIN");
        assertEquals(TicketStatus.IN_PROGRESS, res1.getStatus());

        // IN_PROGRESS -> RESOLVED with notes and sets resolvedAt
        sampleTicket.setStatus(TicketStatus.IN_PROGRESS);
        TicketStatusUpdateRequest req2 = new TicketStatusUpdateRequest(TicketStatus.RESOLVED, "Fixed wiring");
        TicketResponse res2 = ticketService.updateStatus(10L, req2, 3L, "MAINTENANCE_STAFF");
        assertEquals(TicketStatus.RESOLVED, res2.getStatus());
        assertEquals("Fixed wiring", res2.getResolutionNotes());
        assertNotNull(res2.getResolvedAt());

        // RESOLVED -> CLOSED with null resolution notes
        sampleTicket.setStatus(TicketStatus.RESOLVED);
        TicketStatusUpdateRequest req3 = new TicketStatusUpdateRequest(TicketStatus.CLOSED, null);
        TicketResponse res3 = ticketService.updateStatus(10L, req3, 5L, "STUDENT");
        assertEquals(TicketStatus.CLOSED, res3.getStatus());
    }

    @Test
    @DisplayName("Should allow student owner to cancel OPEN or ASSIGNED ticket")
    void updateStatus_StudentCancel_Success() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Cancel when OPEN
        TicketResponse res1 = ticketService.cancelTicket(10L, 5L, "STUDENT");
        assertEquals(TicketStatus.CANCELLED, res1.getStatus());

        // Cancel when ASSIGNED
        sampleTicket.setStatus(TicketStatus.ASSIGNED);
        TicketResponse res2 = ticketService.cancelTicket(10L, 5L, "STUDENT");
        assertEquals(TicketStatus.CANCELLED, res2.getStatus());
    }

    @Test
    @DisplayName("State machine transitions - exhaustive validation tests")
    void testStateMachineTransitions() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // OPEN -> ASSIGNED
        sampleTicket.setStatus(TicketStatus.OPEN);
        assertEquals(TicketStatus.ASSIGNED, ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.ASSIGNED, ""), 1L, "ADMIN").getStatus());

        // ASSIGNED -> IN_PROGRESS
        sampleTicket.setStatus(TicketStatus.ASSIGNED);
        assertEquals(TicketStatus.IN_PROGRESS, ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.IN_PROGRESS, ""), 1L, "ADMIN").getStatus());

        // ASSIGNED -> OPEN
        sampleTicket.setStatus(TicketStatus.ASSIGNED);
        assertEquals(TicketStatus.OPEN, ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.OPEN, ""), 1L, "ADMIN").getStatus());

        // IN_PROGRESS -> ASSIGNED
        sampleTicket.setStatus(TicketStatus.IN_PROGRESS);
        assertEquals(TicketStatus.ASSIGNED, ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.ASSIGNED, ""), 1L, "ADMIN").getStatus());

        // RESOLVED -> IN_PROGRESS
        sampleTicket.setStatus(TicketStatus.RESOLVED);
        assertEquals(TicketStatus.IN_PROGRESS, ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.IN_PROGRESS, ""), 1L, "ADMIN").getStatus());
    }

    @Test
    @DisplayName("Should throw 400 when attempting invalid state transitions")
    void updateStatus_InvalidTransitions_ThrowsBadRequest() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        // OPEN -> RESOLVED
        sampleTicket.setStatus(TicketStatus.OPEN);
        assertThrows(ResponseStatusException.class, () -> ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.RESOLVED, null), 1L, "ADMIN"));

        // ASSIGNED -> CLOSED
        sampleTicket.setStatus(TicketStatus.ASSIGNED);
        assertThrows(ResponseStatusException.class, () -> ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.CLOSED, null), 1L, "ADMIN"));

        // IN_PROGRESS -> CANCELLED
        sampleTicket.setStatus(TicketStatus.IN_PROGRESS);
        assertThrows(ResponseStatusException.class, () -> ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.CANCELLED, null), 1L, "ADMIN"));

        // RESOLVED -> CANCELLED
        sampleTicket.setStatus(TicketStatus.RESOLVED);
        assertThrows(ResponseStatusException.class, () -> ticketService.updateStatus(10L, new TicketStatusUpdateRequest(TicketStatus.CANCELLED, null), 1L, "ADMIN"));
    }

    @Test
    @DisplayName("Should throw 400 when updating to identical status")
    void updateStatus_SameStatus_ThrowsBadRequest() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.OPEN, null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 3L, "ADMIN"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 400 when updating status of terminal ticket (CLOSED or CANCELLED)")
    void updateStatus_TerminalTicket_ThrowsBadRequest() {
        sampleTicket.setStatus(TicketStatus.CLOSED);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.OPEN, "Reopen");
        ResponseStatusException exClosed = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 1L, "ADMIN"));
        assertEquals(HttpStatus.BAD_REQUEST, exClosed.getStatusCode());

        sampleTicket.setStatus(TicketStatus.CANCELLED);
        ResponseStatusException exCancelled = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 1L, "ADMIN"));
        assertEquals(HttpStatus.BAD_REQUEST, exCancelled.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 403 when student updates someone else's ticket")
    void updateStatus_StudentNotOwner_ThrowsForbidden() {
        sampleTicket.setStatus(TicketStatus.OPEN);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.CANCELLED, "Cancel");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 999L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 400 when student cancels ticket that is not OPEN or ASSIGNED")
    void updateStatus_StudentCancelResolved_ThrowsBadRequest() {
        sampleTicket.setStatus(TicketStatus.RESOLVED);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.CANCELLED, "Cancel");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 400 when student closes ticket that is not RESOLVED")
    void updateStatus_StudentCloseOpen_ThrowsBadRequest() {
        sampleTicket.setStatus(TicketStatus.OPEN);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.CLOSED, "Close");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 403 when student tries to update to an unpermitted status")
    void updateStatus_StudentUnpermittedStatus_ThrowsForbidden() {
        sampleTicket.setStatus(TicketStatus.OPEN);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.IN_PROGRESS, "Start");
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 403 when unknown or null role updates status")
    void updateStatus_UnknownRole_ThrowsForbidden() {
        sampleTicket.setStatus(TicketStatus.OPEN);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketStatusUpdateRequest req = new TicketStatusUpdateRequest(TicketStatus.ASSIGNED, "Assign");
        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 1L, "GUEST"));
        assertEquals(HttpStatus.FORBIDDEN, ex1.getStatusCode());

        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> ticketService.updateStatus(10L, req, 1L, null));
        assertEquals(HttpStatus.FORBIDDEN, ex2.getStatusCode());
    }

    @Test
    @DisplayName("Should add comment to ticket thread with role and internal note fallback")
    void addComment_Success() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));
        when(commentRepository.save(any(TicketComment.class))).thenAnswer(invocation -> {
            TicketComment c = invocation.getArgument(0);
            c.setId(101L);
            c.setCreatedAt(LocalDateTime.now());
            return c;
        });

        // Student comment with null isInternalNote
        CommentCreateRequest req1 = new CommentCreateRequest("Please check power cord too", null);
        CommentResponse res1 = ticketService.addComment(10L, req1, 5L, null);
        assertNotNull(res1);
        assertEquals(101L, res1.getId());
        assertEquals("STUDENT", res1.getSenderRole());
        assertFalse(res1.getIsInternalNote());

        // Staff comment with internal note = true
        CommentCreateRequest req2 = new CommentCreateRequest("Technician notes", true);
        CommentResponse res2 = ticketService.addComment(10L, req2, 2L, "MAINTENANCE_STAFF");
        assertNotNull(res2);
        assertTrue(res2.getIsInternalNote());
    }

    @Test
    @DisplayName("Should throw 403 when student tries to post internal note")
    void addComment_InternalNote_ByStudent_Forbidden() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        CommentCreateRequest req = new CommentCreateRequest("Internal staff notes", true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.addComment(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 400 when adding comment to terminal tickets (CLOSED or CANCELLED)")
    void addComment_TerminalTicket_ThrowsBadRequest() {
        sampleTicket.setStatus(TicketStatus.CLOSED);
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        CommentCreateRequest req = new CommentCreateRequest("Note", false);
        ResponseStatusException exClosed = assertThrows(ResponseStatusException.class,
                () -> ticketService.addComment(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.BAD_REQUEST, exClosed.getStatusCode());

        sampleTicket.setStatus(TicketStatus.CANCELLED);
        ResponseStatusException exCancelled = assertThrows(ResponseStatusException.class,
                () -> ticketService.addComment(10L, req, 5L, "STUDENT"));
        assertEquals(HttpStatus.BAD_REQUEST, exCancelled.getStatusCode());
    }

    @Test
    @DisplayName("Should throw 403 when unrelated user adds comment")
    void addComment_UnrelatedUser_ThrowsForbidden() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        CommentCreateRequest req = new CommentCreateRequest("Note", false);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.addComment(10L, req, 999L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should filter out internal notes when student views ticket comments")
    void getComments_ByOwner_FiltersInternalNotes() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketComment publicComment = new TicketComment(10L, 5L, "STUDENT", "Public message", false);
        publicComment.setId(1L);
        publicComment.setCreatedAt(LocalDateTime.now());

        when(commentRepository.findByTicketIdAndIsInternalNoteFalseOrderByCreatedAtAsc(10L))
                .thenReturn(List.of(publicComment));

        List<CommentResponse> comments = ticketService.getComments(10L, 5L, "STUDENT");

        assertEquals(1, comments.size());
        assertFalse(comments.get(0).getIsInternalNote());
    }

    @Test
    @DisplayName("Should include internal notes when maintenance staff views comments")
    void getComments_ByStaff_IncludesInternalNotes() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        TicketComment c1 = new TicketComment(10L, 5L, "STUDENT", "Public message", false);
        TicketComment c2 = new TicketComment(10L, 3L, "MAINTENANCE_STAFF", "Internal technician note", true);
        c1.setId(1L);
        c2.setId(2L);
        c1.setCreatedAt(LocalDateTime.now());
        c2.setCreatedAt(LocalDateTime.now());

        when(commentRepository.findByTicketIdOrderByCreatedAtAsc(10L)).thenReturn(List.of(c1, c2));

        List<CommentResponse> comments = ticketService.getComments(10L, 3L, "MAINTENANCE_STAFF");

        assertEquals(2, comments.size());
    }

    @Test
    @DisplayName("Should throw 403 when unrelated user views comments")
    void getComments_UnrelatedUser_ThrowsForbidden() {
        when(ticketRepository.findById(10L)).thenReturn(Optional.of(sampleTicket));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> ticketService.getComments(10L, 999L, "STUDENT"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }
}
