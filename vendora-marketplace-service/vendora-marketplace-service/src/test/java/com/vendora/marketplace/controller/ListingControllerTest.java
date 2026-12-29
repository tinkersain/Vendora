package com.vendora.marketplace.controller;

import java.math.BigDecimal;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.vendora.marketplace.dto.ListingRequest;
import com.vendora.marketplace.dto.ListingResponse;
import com.vendora.marketplace.dto.ListingSort;
import com.vendora.marketplace.dto.ListingUpdateRequest;
import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingCondition;
import com.vendora.marketplace.entity.ListingStatus;
import com.vendora.marketplace.service.ListingService;

/**
 * ============================================================================
 * LISTING CONTROLLER TEST SUITE
 * ============================================================================
 * 
 * Verifies REST endpoint routing, query parameter mapping, and HTTP responses.
 * ============================================================================
 */
@ExtendWith(MockitoExtension.class)
class ListingControllerTest {

    @Mock
    private ListingService listingService;

    @InjectMocks
    private ListingController listingController;

    private ListingResponse sampleListing;

    @BeforeEach
    void setUp() {
        sampleListing = new ListingResponse();
        sampleListing.setId(1L);
        sampleListing.setTitle("Engineering Textbook");
        sampleListing.setDescription("Hardcover 3rd Edition");
        sampleListing.setPrice(BigDecimal.valueOf(450.00));
        sampleListing.setQuantity(1);
        sampleListing.setCategory(ListingCategory.BOOKS);
        sampleListing.setCondition(ListingCondition.GOOD);
        sampleListing.setStatus(ListingStatus.AVAILABLE);
        sampleListing.setSellerId(10L);
    }

    @Test
    @DisplayName("createListing - returns 201 Created with authenticated user and null user")
    void testCreateListing() {
        ListingRequest request = new ListingRequest();
        when(listingService.createListing(any(ListingRequest.class), eq(10L))).thenReturn(sampleListing);

        // Authenticated header provided
        ResponseEntity<ListingResponse> response1 = listingController.createListing(10L, request);
        assertEquals(HttpStatus.CREATED, response1.getStatusCode());
        assertNotNull(response1.getBody());
        assertEquals("Engineering Textbook", response1.getBody().getTitle());

        // Header null
        when(listingService.createListing(any(ListingRequest.class), eq(null))).thenReturn(sampleListing);
        ResponseEntity<ListingResponse> response2 = listingController.createListing(null, request);
        assertEquals(HttpStatus.CREATED, response2.getStatusCode());
    }

    @Test
    @DisplayName("getAllListings - returns 200 OK")
    void testGetAllListings() {
        when(listingService.getAllListings(null, ListingSort.NEWEST, 0, 12))
                .thenReturn(new PageImpl<>(List.of(sampleListing)));

        var response = listingController.getAllListings(null, ListingSort.NEWEST, 0, 12);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getContent().size());
    }

    @Test
    @DisplayName("getListingById - returns 200 OK")
    void testGetListingById() {
        when(listingService.getListingById(1L)).thenReturn(sampleListing);

        ResponseEntity<ListingResponse> response = listingController.getListingById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    @DisplayName("getListingsBySeller - returns 200 OK")
    void testGetListingsBySeller() {
        when(listingService.getListingsBySeller(10L)).thenReturn(Collections.singletonList(sampleListing));

        ResponseEntity<List<ListingResponse>> response = listingController.getListingsBySeller(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    @DisplayName("searchListings - returns 200 OK")
    void testSearchListings() {
        when(listingService.searchListings("Textbook", null, ListingSort.NEWEST, 0, 12))
                .thenReturn(new PageImpl<>(List.of(sampleListing)));

        var response = listingController.searchListings("Textbook", null, ListingSort.NEWEST, 0, 12);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getContent().size());
    }

    @Test
    @DisplayName("getListingsByCategory - returns 200 OK")
    void testGetListingsByCategory() {
        when(listingService.getListingsByCategory(ListingCategory.BOOKS)).thenReturn(Collections.singletonList(sampleListing));

        ResponseEntity<List<ListingResponse>> response = listingController.getListingsByCategory(ListingCategory.BOOKS);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    @DisplayName("updateListing - returns 200 OK with header and param sellerId")
    void testUpdateListing() {
        ListingUpdateRequest updateReq = new ListingUpdateRequest();
        when(listingService.updateListing(eq(1L), eq(10L), any(ListingUpdateRequest.class))).thenReturn(sampleListing);

        // Header provided
        ResponseEntity<ListingResponse> response1 = listingController.updateListing(1L, 10L, null, updateReq);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(1L, response1.getBody().getId());

        // Header null, param provided
        ResponseEntity<ListingResponse> response2 = listingController.updateListing(1L, null, 10L, updateReq);
        assertEquals(HttpStatus.OK, response2.getStatusCode());
    }

    @Test
    @DisplayName("updateListingStatus - returns 200 OK with header and param sellerId")
    void testUpdateListingStatus() {
        sampleListing.setStatus(ListingStatus.SOLD);
        when(listingService.updateListingStatus(1L, 10L, ListingStatus.SOLD)).thenReturn(sampleListing);

        // Header null, param provided
        ResponseEntity<ListingResponse> response1 = listingController.updateListingStatus(1L, null, 10L, ListingStatus.SOLD);
        assertEquals(HttpStatus.OK, response1.getStatusCode());
        assertEquals(ListingStatus.SOLD, response1.getBody().getStatus());

        // Header provided, param null
        ResponseEntity<ListingResponse> response2 = listingController.updateListingStatus(1L, 10L, null, ListingStatus.SOLD);
        assertEquals(HttpStatus.OK, response2.getStatusCode());
    }

    @Test
    @DisplayName("deleteListing - returns 204 No Content with header and param sellerId")
    void testDeleteListing() {
        doNothing().when(listingService).deleteListing(1L, 10L);

        // Header provided
        ResponseEntity<Void> response1 = listingController.deleteListing(1L, 10L, null);
        assertEquals(HttpStatus.NO_CONTENT, response1.getStatusCode());

        // Header null, param provided
        ResponseEntity<Void> response2 = listingController.deleteListing(1L, null, 10L);
        assertEquals(HttpStatus.NO_CONTENT, response2.getStatusCode());
    }
}
