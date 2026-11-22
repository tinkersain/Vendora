package com.vendora.marketplace.controller;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import com.vendora.marketplace.dto.MarketplaceRequestCreateDto;
import com.vendora.marketplace.dto.MarketplaceRequestResponse;
import com.vendora.marketplace.entity.MarketplaceRequestStatus;
import com.vendora.marketplace.service.MarketplaceRequestService;

/**
 * ============================================================================
 * MARKETPLACE REQUEST CONTROLLER TEST SUITE
 * ============================================================================
 * 
 * Verifies purchase request endpoints, header and query parameter fallbacks,
 * and HTTP response envelopes.
 * ============================================================================
 */
@ExtendWith(MockitoExtension.class)
class MarketplaceRequestControllerTest {

    @Mock
    private MarketplaceRequestService requestService;

    @InjectMocks
    private MarketplaceRequestController controller;

    private MarketplaceRequestResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = new MarketplaceRequestResponse(
                1L, 100L, 10L, 1, "Interested",
                MarketplaceRequestStatus.PENDING, LocalDateTime.now(), LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("createRequest - returns 201 Created with header and param buyerId")
    void testCreateRequest() {
        MarketplaceRequestCreateDto dto = new MarketplaceRequestCreateDto(1, "Interested");
        when(requestService.createRequest(eq(100L), eq(10L), any(MarketplaceRequestCreateDto.class))).thenReturn(sampleResponse);

        // Header provided
        ResponseEntity<MarketplaceRequestResponse> response1 = controller.createRequest(100L, 10L, null, dto);
        assertEquals(HttpStatus.CREATED, response1.getStatusCode());
        assertNotNull(response1.getBody());
        assertEquals(1L, response1.getBody().getId());

        // Header null, param provided
        ResponseEntity<MarketplaceRequestResponse> response2 = controller.createRequest(100L, null, 10L, dto);
        assertEquals(HttpStatus.CREATED, response2.getStatusCode());
    }

    @Test
    @DisplayName("getRequestsForListing - returns 200 OK with header and param sellerId")
    void testGetRequestsForListing() {
        when(requestService.getRequestsForListing(100L, 20L)).thenReturn(Collections.singletonList(sampleResponse));

        // Header provided
        ResponseEntity<List<MarketplaceRequestResponse>> response1 = controller.getRequestsForListing(100L, 20L, null);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(1, response1.getBody().size());

        // Header null, param provided
        ResponseEntity<List<MarketplaceRequestResponse>> response2 = controller.getRequestsForListing(100L, null, 20L);
        assertEquals(HttpStatus.OK, response2.getStatusCode());
    }

    @Test
    @DisplayName("getMyRequests - returns 200 OK with header and param buyerId")
    void testGetMyRequests() {
        when(requestService.getMyRequests(10L)).thenReturn(Collections.singletonList(sampleResponse));

        // Header provided
        ResponseEntity<List<MarketplaceRequestResponse>> response1 = controller.getMyRequests(10L, null);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(1, response1.getBody().size());

        // Header null, param provided
        ResponseEntity<List<MarketplaceRequestResponse>> response2 = controller.getMyRequests(null, 10L);
        assertEquals(HttpStatus.OK, response2.getStatusCode());
    }

    @Test
    @DisplayName("updateRequestStatus - returns 200 OK with header and param sellerId")
    void testUpdateRequestStatus() {
        sampleResponse.setStatus(MarketplaceRequestStatus.ACCEPTED);
        when(requestService.updateRequestStatus(1L, 20L, MarketplaceRequestStatus.ACCEPTED)).thenReturn(sampleResponse);

        // Header provided
        ResponseEntity<MarketplaceRequestResponse> response1 = controller.updateRequestStatus(1L, 20L, null, MarketplaceRequestStatus.ACCEPTED);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(MarketplaceRequestStatus.ACCEPTED, response1.getBody().getStatus());

        // Header null, param provided
        ResponseEntity<MarketplaceRequestResponse> response2 = controller.updateRequestStatus(1L, null, 20L, MarketplaceRequestStatus.ACCEPTED);
        assertEquals(HttpStatus.OK, response2.getStatusCode());
    }

    @Test
    @DisplayName("cancelRequest - returns 200 OK with header and param buyerId")
    void testCancelRequest() {
        sampleResponse.setStatus(MarketplaceRequestStatus.CANCELLED);
        when(requestService.cancelRequest(1L, 10L)).thenReturn(sampleResponse);

        // Header provided
        ResponseEntity<MarketplaceRequestResponse> response1 = controller.cancelRequest(1L, 10L, null);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(MarketplaceRequestStatus.CANCELLED, response1.getBody().getStatus());

        // Header null, param provided
        ResponseEntity<MarketplaceRequestResponse> response2 = controller.cancelRequest(1L, null, 10L);
        assertEquals(HttpStatus.OK, response2.getStatusCode());
    }
}
