package com.vendora.scrap.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.scrap.dto.ScrapAssignmentDto;
import com.vendora.scrap.dto.ScrapRequestDto;
import com.vendora.scrap.dto.ScrapResponseDto;
import com.vendora.scrap.entity.QuantityUnit;
import com.vendora.scrap.entity.ScrapMaterialType;
import com.vendora.scrap.entity.ScrapStatus;
import com.vendora.scrap.service.ScrapService;

/**
 * ============================================================================
 * SCRAP CONTROLLER TEST SUITE
 * ============================================================================
 * 
 * Verifies REST endpoint bindings, HTTP status codes, security role checks,
 * header extraction fallbacks, and error responses.
 * ============================================================================
 */
@ExtendWith(MockitoExtension.class)
class ScrapControllerTest {

    @Mock
    private ScrapService scrapService;

    @InjectMocks
    private ScrapController scrapController;

    private ScrapResponseDto sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = new ScrapResponseDto();
        sampleResponse.setId(1L);
        sampleResponse.setUserId(10L);
        sampleResponse.setMaterialType(ScrapMaterialType.CARDBOARD);
        sampleResponse.setEstimatedQuantity(BigDecimal.valueOf(15.5));
        sampleResponse.setQuantityUnit(QuantityUnit.KG);
        sampleResponse.setStatus(ScrapStatus.PENDING);
        sampleResponse.setPickupLocation("Hostel B, Room 204");
        sampleResponse.setPreferredPickupTime(LocalDateTime.now().plusDays(1));
        sampleResponse.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("createRequest - returns 201 Created with header user ID")
    void testCreateRequest_SuccessWithHeaderUser() {
        ScrapRequestDto dto = new ScrapRequestDto();
        dto.setMaterialType(ScrapMaterialType.CARDBOARD);
        when(scrapService.createRequest(any(ScrapRequestDto.class))).thenReturn(sampleResponse);

        ResponseEntity<ScrapResponseDto> response = scrapController.createRequest(10L, dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    @DisplayName("createRequest - returns 201 Created with body user ID when header is null")
    void testCreateRequest_SuccessWithBodyUser() {
        ScrapRequestDto dto = new ScrapRequestDto();
        dto.setUserId(10L);
        dto.setMaterialType(ScrapMaterialType.CARDBOARD);
        when(scrapService.createRequest(any(ScrapRequestDto.class))).thenReturn(sampleResponse);

        ResponseEntity<ScrapResponseDto> response = scrapController.createRequest(null, dto);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("createRequest - throws 401 Unauthorized if user is null on both header and body")
    void testCreateRequest_Unauthorized() {
        ScrapRequestDto dto = new ScrapRequestDto();
        assertThrows(ResponseStatusException.class,
                () -> scrapController.createRequest(null, dto));
    }

    @Test
    @DisplayName("getMyRequests - returns 200 OK")
    void testGetMyRequests_Success() {
        when(scrapService.getRequestsByUser(10L)).thenReturn(Collections.singletonList(sampleResponse));

        ResponseEntity<List<ScrapResponseDto>> response = scrapController.getMyRequests(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    @DisplayName("getMyRequests - throws 401 Unauthorized when user is null")
    void testGetMyRequests_Unauthorized() {
        assertThrows(ResponseStatusException.class,
                () -> scrapController.getMyRequests(null));
    }

    @Test
    @DisplayName("getAllRequests - Admin, Collection Staff, and App Representative permitted")
    void testGetAllRequests_PermittedRoles() {
        when(scrapService.getAllRequests()).thenReturn(Collections.singletonList(sampleResponse));

        assertEquals(HttpStatus.OK, scrapController.getAllRequests("ADMIN").getStatusCode());
        assertEquals(HttpStatus.OK, scrapController.getAllRequests("COLLECTION_STAFF").getStatusCode());
        assertEquals(HttpStatus.OK, scrapController.getAllRequests("APP_REPRESENTATIVE").getStatusCode());
    }

    @Test
    @DisplayName("getAllRequests - Student forbidden")
    void testGetAllRequests_Forbidden() {
        assertThrows(ResponseStatusException.class,
                () -> scrapController.getAllRequests("STUDENT"));
    }

    @Test
    @DisplayName("getRequestById - Owner and staff roles permitted")
    void testGetRequestById_Permitted() {
        when(scrapService.getRequestById(1L)).thenReturn(sampleResponse);

        // Owner access as STUDENT
        ResponseEntity<ScrapResponseDto> r1 = scrapController.getRequestById(1L, 10L, "STUDENT");
        assertEquals(HttpStatus.OK, r1.getStatusCode());

        // Admin access for non-owner
        ResponseEntity<ScrapResponseDto> r2 = scrapController.getRequestById(1L, 999L, "ADMIN");
        assertEquals(HttpStatus.OK, r2.getStatusCode());

        // Staff access for non-owner
        ResponseEntity<ScrapResponseDto> r3 = scrapController.getRequestById(1L, 999L, "COLLECTION_STAFF");
        assertEquals(HttpStatus.OK, r3.getStatusCode());

        // App representative access
        ResponseEntity<ScrapResponseDto> r4 = scrapController.getRequestById(1L, 999L, "APP_REPRESENTATIVE");
        assertEquals(HttpStatus.OK, r4.getStatusCode());
    }

    @Test
    @DisplayName("getRequestById - Other user or null user forbidden")
    void testGetRequestById_Forbidden() {
        when(scrapService.getRequestById(1L)).thenReturn(sampleResponse);

        // Different user ID
        assertThrows(ResponseStatusException.class,
                () -> scrapController.getRequestById(1L, 99L, "STUDENT"));

        // Null user ID
        assertThrows(ResponseStatusException.class,
                () -> scrapController.getRequestById(1L, null, "STUDENT"));
    }

    @Test
    @DisplayName("getRequestsByUser - Permitted for Admin, Collection Staff, and Representative")
    void testGetRequestsByUser_Permitted() {
        when(scrapService.getRequestsByUser(10L)).thenReturn(Collections.singletonList(sampleResponse));

        assertEquals(HttpStatus.OK, scrapController.getRequestsByUser(10L, "ADMIN").getStatusCode());
        assertEquals(HttpStatus.OK, scrapController.getRequestsByUser(10L, "COLLECTION_STAFF").getStatusCode());
        assertEquals(HttpStatus.OK, scrapController.getRequestsByUser(10L, "APP_REPRESENTATIVE").getStatusCode());
    }

    @Test
    @DisplayName("getRequestsByUser - Student forbidden")
    void testGetRequestsByUser_Forbidden() {
        assertThrows(ResponseStatusException.class,
                () -> scrapController.getRequestsByUser(10L, "STUDENT"));
    }

    @Test
    @DisplayName("getRequestsByStaff - Permitted for Admin, Staff, and Representative")
    void testGetRequestsByStaff_Permitted() {
        when(scrapService.getRequestsByStaff(50L)).thenReturn(Collections.singletonList(sampleResponse));

        assertEquals(HttpStatus.OK, scrapController.getRequestsByStaff(50L, "ADMIN").getStatusCode());
        assertEquals(HttpStatus.OK, scrapController.getRequestsByStaff(50L, "COLLECTION_STAFF").getStatusCode());
        assertEquals(HttpStatus.OK, scrapController.getRequestsByStaff(50L, "APP_REPRESENTATIVE").getStatusCode());
    }

    @Test
    @DisplayName("getRequestsByStaff - Student forbidden")
    void testGetRequestsByStaff_Forbidden() {
        assertThrows(ResponseStatusException.class,
                () -> scrapController.getRequestsByStaff(50L, "STUDENT"));
    }

    @Test
    @DisplayName("assignStaff - Admin permitted")
    void testAssignStaff_Admin() {
        ScrapAssignmentDto assignDto = new ScrapAssignmentDto(50L);
        when(scrapService.assignStaff(eq(1L), any(ScrapAssignmentDto.class))).thenReturn(sampleResponse);

        ResponseEntity<ScrapResponseDto> response = scrapController.assignStaff(1L, "ADMIN", assignDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("assignStaff - Non-admin forbidden")
    void testAssignStaff_Forbidden() {
        ScrapAssignmentDto assignDto = new ScrapAssignmentDto(50L);
        assertThrows(ResponseStatusException.class,
                () -> scrapController.assignStaff(1L, "COLLECTION_STAFF", assignDto));
        assertThrows(ResponseStatusException.class,
                () -> scrapController.assignStaff(1L, "STUDENT", assignDto));
    }

    @Test
    @DisplayName("updateStatus - Collection staff and Admin permitted")
    void testUpdateStatus_StaffAndAdmin() {
        sampleResponse.setStatus(ScrapStatus.COLLECTED);
        when(scrapService.updateStatus(1L, ScrapStatus.COLLECTED)).thenReturn(sampleResponse);

        ResponseEntity<ScrapResponseDto> r1 = scrapController.updateStatus(1L, 50L, "COLLECTION_STAFF", ScrapStatus.COLLECTED);
        assertEquals(HttpStatus.OK, r1.getStatusCode());

        ResponseEntity<ScrapResponseDto> r2 = scrapController.updateStatus(1L, 50L, "ADMIN", ScrapStatus.COLLECTED);
        assertEquals(HttpStatus.OK, r2.getStatusCode());
    }

    @Test
    @DisplayName("updateStatus - Student forbidden")
    void testUpdateStatus_Forbidden() {
        assertThrows(ResponseStatusException.class,
                () -> scrapController.updateStatus(1L, 10L, "STUDENT", ScrapStatus.COLLECTED));
    }

    @Test
    @DisplayName("cancelRequest - returns 200 OK with header and param fallback")
    void testCancelRequest() {
        sampleResponse.setStatus(ScrapStatus.CANCELLED);
        when(scrapService.cancelRequest(1L, 10L)).thenReturn(sampleResponse);

        // Header user ID supplied
        ResponseEntity<ScrapResponseDto> r1 = scrapController.cancelRequest(1L, 10L, null);
        assertEquals(HttpStatus.OK, r1.getStatusCode());

        // Header null, param user ID supplied
        ResponseEntity<ScrapResponseDto> r2 = scrapController.cancelRequest(1L, null, 10L);
        assertEquals(HttpStatus.OK, r2.getStatusCode());
    }
}
