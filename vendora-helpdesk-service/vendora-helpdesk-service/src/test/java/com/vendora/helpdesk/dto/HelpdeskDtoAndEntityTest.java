package com.vendora.helpdesk.dto;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.vendora.helpdesk.entity.Ticket;
import com.vendora.helpdesk.entity.TicketCategory;
import com.vendora.helpdesk.entity.TicketComment;
import com.vendora.helpdesk.entity.TicketPriority;
import com.vendora.helpdesk.entity.TicketStatus;

/**
 * Comprehensive entity and DTO tests for Vendora Helpdesk Service.
 */
class HelpdeskDtoAndEntityTest {

    @Test
    @DisplayName("Ticket entity lifecycle callbacks and getters/setters")
    void testTicketEntityAndDtos() {
        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setTicketNumber("HD-ABC123");
        ticket.setUserId(10L);
        ticket.setTitle("Water leakage");
        ticket.setDescription("Tap dripping in washroom");
        ticket.setCategory(TicketCategory.PLUMBING);
        ticket.setPriority(TicketPriority.MEDIUM);
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setLocation("Hostel 2, 1st Floor");
        ticket.setAssignedStaffId(5L);
        ticket.setResolutionNotes("Fixed washer");
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);
        ticket.setResolvedAt(now);

        assertEquals(1L, ticket.getId());
        assertEquals("HD-ABC123", ticket.getTicketNumber());
        assertEquals(10L, ticket.getUserId());
        assertEquals("Water leakage", ticket.getTitle());
        assertEquals("Tap dripping in washroom", ticket.getDescription());
        assertEquals(TicketCategory.PLUMBING, ticket.getCategory());
        assertEquals(TicketPriority.MEDIUM, ticket.getPriority());
        assertEquals(TicketStatus.OPEN, ticket.getStatus());
        assertEquals("Hostel 2, 1st Floor", ticket.getLocation());
        assertEquals(5L, ticket.getAssignedStaffId());
        assertEquals("Fixed washer", ticket.getResolutionNotes());
        assertEquals(now, ticket.getCreatedAt());
        assertEquals(now, ticket.getUpdatedAt());
        assertEquals(now, ticket.getResolvedAt());

        // Test onCreate lifecycle callback with null defaults
        Ticket freshTicket = new Ticket();
        freshTicket.onCreate();
        assertEquals(TicketStatus.OPEN, freshTicket.getStatus());
        assertEquals(TicketPriority.MEDIUM, freshTicket.getPriority());
        assertNotNull(freshTicket.getCreatedAt());
        assertNotNull(freshTicket.getUpdatedAt());

        // Test onCreate when status and priority are pre-set (covers false branch of null check)
        Ticket presetTicket = new Ticket();
        presetTicket.setStatus(TicketStatus.IN_PROGRESS);
        presetTicket.setPriority(TicketPriority.URGENT);
        presetTicket.onCreate();
        assertEquals(TicketStatus.IN_PROGRESS, presetTicket.getStatus());
        assertEquals(TicketPriority.URGENT, presetTicket.getPriority());

        // Test onUpdate lifecycle callback
        freshTicket.onUpdate();
        assertNotNull(freshTicket.getUpdatedAt());

        // Test TicketCreateRequest full getters, setters, and constructors
        TicketCreateRequest createReq = new TicketCreateRequest(
                "Water leakage", "Tap dripping", TicketCategory.PLUMBING, TicketPriority.MEDIUM, "Hostel 2"
        );
        assertEquals("Water leakage", createReq.getTitle());
        assertEquals("Tap dripping", createReq.getDescription());
        assertEquals(TicketCategory.PLUMBING, createReq.getCategory());
        assertEquals(TicketPriority.MEDIUM, createReq.getPriority());
        assertEquals("Hostel 2", createReq.getLocation());

        TicketCreateRequest emptyCreateReq = new TicketCreateRequest();
        emptyCreateReq.setTitle("Electrical Spark");
        emptyCreateReq.setDescription("Spark in switchboard");
        emptyCreateReq.setCategory(TicketCategory.ELECTRICAL);
        emptyCreateReq.setPriority(TicketPriority.HIGH);
        emptyCreateReq.setLocation("Lab 4");

        assertEquals("Electrical Spark", emptyCreateReq.getTitle());
        assertEquals("Spark in switchboard", emptyCreateReq.getDescription());
        assertEquals(TicketCategory.ELECTRICAL, emptyCreateReq.getCategory());
        assertEquals(TicketPriority.HIGH, emptyCreateReq.getPriority());
        assertEquals("Lab 4", emptyCreateReq.getLocation());

        // Default priority constructor when priority is null
        TicketCreateRequest defaultPriReq = new TicketCreateRequest("Title", "Desc", TicketCategory.OTHER, null, "Loc");
        assertEquals(TicketPriority.MEDIUM, defaultPriReq.getPriority());

        // TicketResponse tests
        TicketResponse resp = new TicketResponse();
        resp.setId(1L);
        resp.setTicketNumber("HD-ABC123");
        resp.setUserId(10L);
        resp.setTitle("Water leakage");
        resp.setDescription("Tap dripping");
        resp.setCategory(TicketCategory.PLUMBING);
        resp.setPriority(TicketPriority.MEDIUM);
        resp.setStatus(TicketStatus.OPEN);
        resp.setLocation("Hostel 2");
        resp.setAssignedStaffId(5L);
        resp.setResolutionNotes("Resolved");
        resp.setCreatedAt(now);
        resp.setUpdatedAt(now);
        resp.setResolvedAt(now);
        resp.setCommentCount(3);

        assertEquals(1L, resp.getId());
        assertEquals("HD-ABC123", resp.getTicketNumber());
        assertEquals(10L, resp.getUserId());
        assertEquals("Water leakage", resp.getTitle());
        assertEquals("Tap dripping", resp.getDescription());
        assertEquals(TicketCategory.PLUMBING, resp.getCategory());
        assertEquals(TicketPriority.MEDIUM, resp.getPriority());
        assertEquals(TicketStatus.OPEN, resp.getStatus());
        assertEquals("Hostel 2", resp.getLocation());
        assertEquals(5L, resp.getAssignedStaffId());
        assertEquals("Resolved", resp.getResolutionNotes());
        assertEquals(now, resp.getCreatedAt());
        assertEquals(now, resp.getUpdatedAt());
        assertEquals(now, resp.getResolvedAt());
        assertEquals(3, resp.getCommentCount());

        // fromEntity tests
        TicketResponse fromEntity1 = TicketResponse.fromEntity(ticket);
        assertEquals(0, fromEntity1.getCommentCount());
        TicketResponse fromEntity2 = TicketResponse.fromEntity(ticket, 5);
        assertEquals(5, fromEntity2.getCommentCount());

        // TicketAssignRequest constructors
        TicketAssignRequest assignReq = new TicketAssignRequest(5L);
        assertEquals(5L, assignReq.getStaffId());
        TicketAssignRequest emptyAssignReq = new TicketAssignRequest();
        emptyAssignReq.setStaffId(8L);
        assertEquals(8L, emptyAssignReq.getStaffId());

        // TicketStatusUpdateRequest constructors
        TicketStatusUpdateRequest statusReq = new TicketStatusUpdateRequest(TicketStatus.RESOLVED, "Done");
        assertEquals(TicketStatus.RESOLVED, statusReq.getStatus());
        assertEquals("Done", statusReq.getResolutionNotes());

        TicketStatusUpdateRequest emptyStatusReq = new TicketStatusUpdateRequest();
        emptyStatusReq.setStatus(TicketStatus.IN_PROGRESS);
        emptyStatusReq.setResolutionNotes("Started");
        assertEquals(TicketStatus.IN_PROGRESS, emptyStatusReq.getStatus());
        assertEquals("Started", emptyStatusReq.getResolutionNotes());
    }

    @Test
    @DisplayName("TicketComment entity and DTO tests with all null and non-null branches")
    void testTicketCommentEntityAndDtos() {
        LocalDateTime now = LocalDateTime.now();

        // Constructor with null isInternalNote
        TicketComment commentWithNullInternal = new TicketComment(10L, 2L, "STUDENT", "Hello", null);
        assertFalse(commentWithNullInternal.getIsInternalNote());

        // Constructor with non-null isInternalNote
        TicketComment commentWithTrueInternal = new TicketComment(10L, 2L, "MAINTENANCE_STAFF", "Internal note", true);
        assertTrue(commentWithTrueInternal.getIsInternalNote());

        // Default constructor and setters
        TicketComment c = new TicketComment();
        c.setId(1L);
        c.setTicketId(10L);
        c.setSenderId(3L);
        c.setSenderRole("ADMIN");
        c.setMessage("Test note");
        c.setIsInternalNote(null);
        c.setCreatedAt(now);

        assertEquals(1L, c.getId());
        assertEquals(10L, c.getTicketId());
        assertEquals(3L, c.getSenderId());
        assertEquals("ADMIN", c.getSenderRole());
        assertEquals("Test note", c.getMessage());
        assertNull(c.getIsInternalNote());
        assertEquals(now, c.getCreatedAt());

        // Test onCreate with null isInternalNote
        c.onCreate();
        assertFalse(c.getIsInternalNote());
        assertNotNull(c.getCreatedAt());

        // Test onCreate when isInternalNote is already set to true
        c.setIsInternalNote(true);
        c.onCreate();
        assertTrue(c.getIsInternalNote());

        // CommentCreateRequest constructor with null and non-null
        CommentCreateRequest req1 = new CommentCreateRequest("Msg", null);
        assertFalse(req1.getIsInternalNote());
        CommentCreateRequest req2 = new CommentCreateRequest("Msg", true);
        assertTrue(req2.getIsInternalNote());
        CommentCreateRequest req3 = new CommentCreateRequest();
        req3.setMessage("Msg3");
        req3.setIsInternalNote(false);
        assertEquals("Msg3", req3.getMessage());
        assertFalse(req3.getIsInternalNote());

        // CommentResponse fromEntity
        c.setIsInternalNote(true);
        CommentResponse cResp = CommentResponse.fromEntity(c);
        assertEquals(1L, cResp.getId());
        assertEquals(10L, cResp.getTicketId());
        assertEquals(3L, cResp.getSenderId());
        assertEquals("ADMIN", cResp.getSenderRole());
        assertEquals("Test note", cResp.getMessage());
        assertTrue(cResp.getIsInternalNote());
        assertNotNull(cResp.getCreatedAt());

        CommentResponse emptyCResp = new CommentResponse();
        assertNotNull(emptyCResp);
    }

    @Test
    @DisplayName("Verify enum values for TicketCategory, TicketPriority, TicketStatus")
    void testEnums() {
        assertEquals(8, TicketCategory.values().length);
        assertNotNull(TicketCategory.valueOf("ELECTRICAL"));
        assertNotNull(TicketCategory.valueOf("PLUMBING"));
        assertNotNull(TicketCategory.valueOf("FURNITURE"));
        assertNotNull(TicketCategory.valueOf("INTERNET_WIFI"));
        assertNotNull(TicketCategory.valueOf("LAB_EQUIPMENT"));
        assertNotNull(TicketCategory.valueOf("SANITATION"));
        assertNotNull(TicketCategory.valueOf("AC_COOLING"));
        assertNotNull(TicketCategory.valueOf("OTHER"));

        assertEquals(4, TicketPriority.values().length);
        assertNotNull(TicketPriority.valueOf("LOW"));
        assertNotNull(TicketPriority.valueOf("MEDIUM"));
        assertNotNull(TicketPriority.valueOf("HIGH"));
        assertNotNull(TicketPriority.valueOf("URGENT"));

        assertEquals(6, TicketStatus.values().length);
        assertNotNull(TicketStatus.valueOf("OPEN"));
        assertNotNull(TicketStatus.valueOf("ASSIGNED"));
        assertNotNull(TicketStatus.valueOf("IN_PROGRESS"));
        assertNotNull(TicketStatus.valueOf("RESOLVED"));
        assertNotNull(TicketStatus.valueOf("CLOSED"));
        assertNotNull(TicketStatus.valueOf("CANCELLED"));
    }
}
