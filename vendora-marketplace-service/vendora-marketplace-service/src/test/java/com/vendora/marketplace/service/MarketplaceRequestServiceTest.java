package com.vendora.marketplace.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.marketplace.dto.MarketplaceRequestCreateDto;
import com.vendora.marketplace.dto.MarketplaceRequestResponse;
import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.entity.ListingStatus;
import com.vendora.marketplace.entity.MarketplaceRequest;
import com.vendora.marketplace.entity.MarketplaceRequestStatus;
import com.vendora.marketplace.repository.ListingRepository;
import com.vendora.marketplace.repository.MarketplaceRequestRepository;

/**
 * ============================================================================
 * MARKETPLACE PURCHASE REQUEST SERVICE TEST SUITE
 * ============================================================================
 * 
 * Verifies purchase requests, stock checking, seller approvals/rejections,
 * quantity decrement, SOLD status transitions, and buyer cancellations.
 * ============================================================================
 */
class MarketplaceRequestServiceTest {

    private MarketplaceRequestRepository requestRepository;
    private ListingRepository listingRepository;
    private MarketplaceRequestService requestService;

    @BeforeEach
    void setUp() {
        requestRepository = mock(MarketplaceRequestRepository.class);
        listingRepository = mock(ListingRepository.class);
        requestService = new MarketplaceRequestService(requestRepository, listingRepository);
    }

    @Test
    @DisplayName("Create request successfully")
    void testCreateRequestSuccess() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(5);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        MarketplaceRequest saved = new MarketplaceRequest();
        saved.setId(100L);
        saved.setListingId(1L);
        saved.setBuyerId(20L);
        saved.setRequestedQuantity(2);
        saved.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.save(any(MarketplaceRequest.class))).thenReturn(saved);

        MarketplaceRequestResponse resp = requestService.createRequest(1L, 20L, new MarketplaceRequestCreateDto(2, "I want to buy"));
        assertNotNull(resp);
        assertEquals(100L, resp.getId());
        assertEquals(MarketplaceRequestStatus.PENDING, resp.getStatus());
    }

    @Test
    @DisplayName("Create request throws 404 when listing does not exist")
    void testCreateRequest_ListingNotFound_ThrowsNotFound() {
        when(listingRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.createRequest(999L, 20L, new MarketplaceRequestCreateDto(1, "Buy")));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("Create request throws 409 Conflict when listing is not AVAILABLE")
    void testCreateRequest_ListingNotAvailable_ThrowsConflict() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.SOLD);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.createRequest(1L, 20L, new MarketplaceRequestCreateDto(1, "Buy")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("Create request throws 400 when seller requests own listing")
    void testCreateRequestOwnListing() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(5);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.createRequest(1L, 10L, new MarketplaceRequestCreateDto(1, "Self buy")));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Create request throws 400 when requested quantity exceeds available stock")
    void testCreateRequestQuantityExceeded() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(2);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.createRequest(1L, 20L, new MarketplaceRequestCreateDto(5, "Too many")));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Accept request reduces quantity to 0 and transitions listing to SOLD")
    void testAcceptRequestReducesQuantity_ToSold() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(3);
        listing.setStatus(ListingStatus.AVAILABLE);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);
        req.setBuyerId(20L);
        req.setRequestedQuantity(3);
        req.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(requestRepository.save(any(MarketplaceRequest.class))).thenAnswer(i -> i.getArgument(0));

        MarketplaceRequestResponse resp = requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.ACCEPTED);
        assertEquals(MarketplaceRequestStatus.ACCEPTED, resp.getStatus());
        assertEquals(0, listing.getQuantity());
        assertEquals(ListingStatus.SOLD, listing.getStatus());
    }

    @Test
    @DisplayName("Accept request reduces quantity while remaining stock keeps status AVAILABLE")
    void testAcceptRequestReducesQuantity_RemainsAvailable() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(5);
        listing.setStatus(ListingStatus.AVAILABLE);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);
        req.setBuyerId(20L);
        req.setRequestedQuantity(2);
        req.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(requestRepository.save(any(MarketplaceRequest.class))).thenAnswer(i -> i.getArgument(0));

        MarketplaceRequestResponse resp = requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.ACCEPTED);
        assertEquals(MarketplaceRequestStatus.ACCEPTED, resp.getStatus());
        assertEquals(3, listing.getQuantity());
        assertEquals(ListingStatus.AVAILABLE, listing.getStatus());
    }

    @Test
    @DisplayName("Accept request throws 409 Conflict when listing is not AVAILABLE during acceptance")
    void testAcceptRequest_ListingNotAvailable_ThrowsConflict() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(5);
        listing.setStatus(ListingStatus.RESERVED);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);
        req.setBuyerId(20L);
        req.setRequestedQuantity(2);
        req.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.ACCEPTED));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("Get requests for listing succeeds for seller")
    void testGetRequestsForListing_Success() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(requestRepository.findByListingId(1L)).thenReturn(List.of(req));

        List<MarketplaceRequestResponse> list = requestService.getRequestsForListing(1L, 10L);
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("Get requests for listing throws 403 when non-seller views")
    void testGetRequestsForListing_Forbidden() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.getRequestsForListing(1L, 999L));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Get requests for listing throws 404 when listing not found")
    void testGetRequestsForListing_NotFound() {
        when(listingRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.getRequestsForListing(999L, 10L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("Buyer gets their submitted requests")
    void testGetMyRequests() {
        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setBuyerId(20L);

        when(requestRepository.findByBuyerId(20L)).thenReturn(List.of(req));

        List<MarketplaceRequestResponse> list = requestService.getMyRequests(20L);
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("Update request status to REJECTED succeeds for seller")
    void testUpdateRequestStatus_Rejected() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);
        req.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(requestRepository.save(any(MarketplaceRequest.class))).thenAnswer(i -> i.getArgument(0));

        MarketplaceRequestResponse resp = requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.REJECTED);
        assertEquals(MarketplaceRequestStatus.REJECTED, resp.getStatus());
    }

    @Test
    @DisplayName("Update request status throws 403 when non-seller updates request")
    void testUpdateRequestStatus_Forbidden() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.updateRequestStatus(50L, 999L, MarketplaceRequestStatus.REJECTED));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Update request status throws 400 when request is not PENDING")
    void testUpdateRequestStatus_NotPending_ThrowsBadRequest() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);
        req.setStatus(MarketplaceRequestStatus.ACCEPTED);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.REJECTED));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Update request status throws 404 when request or listing does not exist")
    void testUpdateRequestStatus_NotFound() {
        // Request not found
        when(requestRepository.findById(999L)).thenReturn(Optional.empty());
        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class,
                () -> requestService.updateRequestStatus(999L, 10L, MarketplaceRequestStatus.REJECTED));
        assertEquals(HttpStatus.NOT_FOUND, ex1.getStatusCode());

        // Listing not found
        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(888L);
        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(888L)).thenReturn(Optional.empty());

        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.REJECTED));
        assertEquals(HttpStatus.NOT_FOUND, ex2.getStatusCode());
    }

    @Test
    @DisplayName("Update request status throws 409 when available quantity is less than requested quantity")
    void testUpdateRequestStatus_NotEnoughQuantity_ThrowsConflict() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setQuantity(1);
        listing.setStatus(ListingStatus.AVAILABLE);

        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setListingId(1L);
        req.setRequestedQuantity(5);
        req.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.updateRequestStatus(50L, 10L, MarketplaceRequestStatus.ACCEPTED));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("Buyer cancels request successfully")
    void testCancelRequest_Success() {
        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setBuyerId(20L);
        req.setStatus(MarketplaceRequestStatus.PENDING);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));
        when(requestRepository.save(any(MarketplaceRequest.class))).thenAnswer(i -> i.getArgument(0));

        MarketplaceRequestResponse resp = requestService.cancelRequest(50L, 20L);
        assertEquals(MarketplaceRequestStatus.CANCELLED, resp.getStatus());
    }

    @Test
    @DisplayName("Cancel request throws 403 when non-buyer cancels request")
    void testCancelRequest_Forbidden() {
        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setBuyerId(20L);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.cancelRequest(50L, 999L));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Cancel request throws 400 when request is not PENDING")
    void testCancelRequest_NotPending_ThrowsBadRequest() {
        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(50L);
        req.setBuyerId(20L);
        req.setStatus(MarketplaceRequestStatus.ACCEPTED);

        when(requestRepository.findById(50L)).thenReturn(Optional.of(req));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.cancelRequest(50L, 20L));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Cancel request throws 404 when request is not found")
    void testCancelRequest_NotFound() {
        when(requestRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> requestService.cancelRequest(999L, 20L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("Seller cannot set a status other than ACCEPTED or REJECTED")
    void testUpdateRequestStatus_InvalidTarget() {
        for (MarketplaceRequestStatus status : List.of(MarketplaceRequestStatus.PENDING, MarketplaceRequestStatus.CANCELLED)) {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> requestService.updateRequestStatus(50L, 10L, status));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }
    }

    @Test
    @DisplayName("Buyer's list includes listing details, and still works for deleted listings")
    void testGetMyRequests_ListingDetails() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setTitle("Lamp");
        MarketplaceRequest active = new MarketplaceRequest();
        active.setListingId(1L);
        MarketplaceRequest deleted = new MarketplaceRequest();
        deleted.setListingId(2L);
        when(requestRepository.findByBuyerId(20L)).thenReturn(List.of(active, deleted));
        when(listingRepository.findAllById(List.of(1L, 2L))).thenReturn(List.of(listing));

        List<MarketplaceRequestResponse> list = requestService.getMyRequests(20L);
        assertEquals("Lamp", list.get(0).getListingTitle());
        assertEquals(10L, list.get(0).getSellerId());
        assertEquals(null, list.get(1).getListingTitle());
    }
}
