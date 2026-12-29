package com.vendora.marketplace.service;

import java.math.BigDecimal;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.marketplace.dto.ListingRequest;
import com.vendora.marketplace.dto.ListingResponse;
import com.vendora.marketplace.dto.ListingSort;
import com.vendora.marketplace.dto.ListingUpdateRequest;
import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingCondition;
import com.vendora.marketplace.entity.ListingStatus;
import com.vendora.marketplace.repository.ListingRepository;

/**
 * ============================================================================
 * LISTING SERVICE TEST SUITE
 * ============================================================================
 * 
 * Verifies catalog operations, search validations, ownership verification,
 * quantity adjustments, and status transitions.
 * ============================================================================
 */
class ListingServiceTest {

    private ListingRepository listingRepository;
    private ListingService listingService;

    @BeforeEach
    void setUp() {
        listingRepository = mock(ListingRepository.class);
        listingService = new ListingService(listingRepository);
    }

    @Test
    @DisplayName("Create listing with authenticated seller ID and positive quantity")
    void testCreateListing() {
        ListingRequest req = new ListingRequest();
        req.setTitle("Calculus Book");
        req.setDescription("Used for 1 semester");
        req.setPrice(new BigDecimal("350.00"));
        req.setQuantity(2);
        req.setCategory(ListingCategory.BOOKS);
        req.setCondition(ListingCondition.GOOD);

        Listing saved = new Listing();
        saved.setId(1L);
        saved.setTitle("Calculus Book");
        saved.setPrice(new BigDecimal("350.00"));
        saved.setQuantity(2);
        saved.setSellerId(10L);
        saved.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.save(any(Listing.class))).thenReturn(saved);

        ListingResponse resp = listingService.createListing(req, 10L);
        assertNotNull(resp);
        assertEquals(1L, resp.getId());
        assertEquals("Calculus Book", resp.getTitle());
        assertEquals(10L, resp.getSellerId());
        assertEquals(2, resp.getQuantity());
    }

    @Test
    @DisplayName("Create listing with null authenticatedSellerId fallback, and null or non-positive quantity")
    void testCreateListing_FallbackBranches() {
        // Fallback to request.getSellerId() when authenticatedSellerId is null
        ListingRequest req = new ListingRequest();
        req.setTitle("Notebook");
        req.setPrice(BigDecimal.valueOf(50.00));
        req.setSellerId(25L);
        req.setQuantity(null); // covers request.getQuantity() == null branch

        when(listingRepository.save(any(Listing.class))).thenAnswer(i -> {
            Listing l = i.getArgument(0);
            l.setId(2L);
            return l;
        });

        ListingResponse resp1 = listingService.createListing(req, null);
        assertNotNull(resp1);
        assertEquals(25L, resp1.getSellerId());
        assertEquals(1, resp1.getQuantity());

        // Zero quantity fallback (request.getQuantity() <= 0)
        req.setQuantity(0);
        ListingResponse resp2 = listingService.createListing(req, 30L);
        assertEquals(1, resp2.getQuantity());
    }

    @Test
    @DisplayName("Get listing by ID returns detailed response")
    void testGetListingById() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setTitle("Test");
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ListingResponse resp = listingService.getListingById(1L);
        assertEquals(1L, resp.getId());
    }

    @Test
    @DisplayName("Update listing successfully by owner")
    void testUpdateListingSuccess() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setTitle("Old Title");
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(listingRepository.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        ListingUpdateRequest updateReq = new ListingUpdateRequest();
        updateReq.setTitle("New Title");
        updateReq.setPrice(new BigDecimal("400.00"));
        updateReq.setQuantity(3);
        updateReq.setCategory(ListingCategory.BOOKS);
        updateReq.setCondition(ListingCondition.LIKE_NEW);

        ListingResponse resp = listingService.updateListing(1L, 10L, updateReq);
        assertEquals("New Title", resp.getTitle());
        assertEquals(3, resp.getQuantity());
    }

    @Test
    @DisplayName("Update listing with null or non-positive quantity preserves existing quantity")
    void testUpdateListing_NullOrZeroQuantity() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setTitle("Old Title");
        listing.setQuantity(5);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(listingRepository.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        // Null quantity
        ListingUpdateRequest updateReq = new ListingUpdateRequest();
        updateReq.setTitle("New Title");
        updateReq.setPrice(new BigDecimal("400.00"));
        updateReq.setQuantity(null);
        updateReq.setCategory(ListingCategory.BOOKS);
        updateReq.setCondition(ListingCondition.LIKE_NEW);

        ListingResponse resp1 = listingService.updateListing(1L, 10L, updateReq);
        assertEquals(5, resp1.getQuantity());

        // Zero quantity
        updateReq.setQuantity(0);
        ListingResponse resp2 = listingService.updateListing(1L, 10L, updateReq);
        assertEquals(5, resp2.getQuantity());
    }

    @Test
    @DisplayName("Update listing throws 403 Forbidden when unauthorized seller attempts modification")
    void testUpdateListingForbidden() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ListingUpdateRequest updateReq = new ListingUpdateRequest();
        updateReq.setTitle("New Title");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.updateListing(1L, 99L, updateReq));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Update listing throws 409 Conflict when listing is not AVAILABLE")
    void testUpdateListing_NotAvailable_ThrowsConflict() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.SOLD);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ListingUpdateRequest updateReq = new ListingUpdateRequest();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.updateListing(1L, 10L, updateReq));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("Delete listing successfully by owner")
    void testDeleteListingSuccess() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        listingService.deleteListing(1L, 10L);
        verify(listingRepository).delete(listing);
    }

    @Test
    @DisplayName("Delete listing throws 403 when caller is not owner")
    void testDeleteListing_Forbidden() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.deleteListing(1L, 999L));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Get all available listings")
    void testGetAllListings() {
        Listing l = new Listing();
        l.setId(1L);
        l.setStatus(ListingStatus.AVAILABLE);
        when(listingRepository.browse("", ListingCategory.BOOKS, PageRequest.of(1, 100, ListingSort.PRICE_LOW.toSort())))
                .thenReturn(new PageImpl<>(List.of(l)));

        // Page sizes above 100 are cut down to 100
        var res = listingService.getAllListings(ListingCategory.BOOKS, ListingSort.PRICE_LOW, 1, 5000);
        assertEquals(1, res.getContent().size());
    }

    @Test
    @DisplayName("Get listings by seller")
    void testGetListingsBySeller() {
        Listing l = new Listing();
        l.setId(1L);
        l.setSellerId(10L);
        when(listingRepository.findBySellerId(10L)).thenReturn(List.of(l));

        List<ListingResponse> res = listingService.getListingsBySeller(10L);
        assertEquals(1, res.size());
    }

    @Test
    @DisplayName("Search listings successfully with non-blank keyword")
    void testSearchListings_Success() {
        Listing l = new Listing();
        l.setId(1L);
        l.setTitle("Calculus Book");
        when(listingRepository.browse("calc", null, PageRequest.of(0, 12, ListingSort.NEWEST.toSort())))
                .thenReturn(new PageImpl<>(List.of(l)));

        var res = listingService.searchListings(" calc ", null, ListingSort.NEWEST, 0, 12);
        assertEquals(1, res.getContent().size());
    }

    @Test
    @DisplayName("Search listings throws 400 when keyword is null or blank")
    void testSearchListings_BlankKeyword_ThrowsBadRequest() {
        // Blank string
        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class,
                () -> listingService.searchListings("  ", null, ListingSort.NEWEST, 0, 12));
        assertEquals(HttpStatus.BAD_REQUEST, ex1.getStatusCode());

        // Null string
        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> listingService.searchListings(null, null, ListingSort.NEWEST, 0, 12));
        assertEquals(HttpStatus.BAD_REQUEST, ex2.getStatusCode());
    }

    @Test
    @DisplayName("Get listings by category")
    void testGetListingsByCategory() {
        Listing l = new Listing();
        l.setId(1L);
        l.setCategory(ListingCategory.BOOKS);
        when(listingRepository.findByCategoryAndStatus(ListingCategory.BOOKS, ListingStatus.AVAILABLE))
                .thenReturn(List.of(l));

        List<ListingResponse> res = listingService.getListingsByCategory(ListingCategory.BOOKS);
        assertEquals(1, res.size());
    }

    @Test
    @DisplayName("Update listing status to RESERVED and REMOVED")
    void testUpdateListingStatus_Success() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));
        when(listingRepository.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        // AVAILABLE -> RESERVED
        ListingResponse res1 = listingService.updateListingStatus(1L, 10L, ListingStatus.RESERVED);
        assertEquals(ListingStatus.RESERVED, res1.getStatus());

        // Non-AVAILABLE -> REMOVED is permitted
        listing.setStatus(ListingStatus.SOLD);
        ListingResponse res2 = listingService.updateListingStatus(1L, 10L, ListingStatus.REMOVED);
        assertEquals(ListingStatus.REMOVED, res2.getStatus());
    }

    @Test
    @DisplayName("Update listing status throws 409 when non-available listing transitions to non-REMOVED status")
    void testUpdateListingStatus_NotAvailable_ThrowsConflict() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.SOLD);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.updateListingStatus(1L, 10L, ListingStatus.RESERVED));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("Update listing status throws 403 when non-owner updates status")
    void testUpdateListingStatus_Forbidden() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.updateListingStatus(1L, 999L, ListingStatus.SOLD));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("Update listing status throws 400 when invalid status is provided")
    void testUpdateListingStatus_InvalidStatus_ThrowsBadRequest() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setSellerId(10L);
        listing.setStatus(ListingStatus.AVAILABLE);

        when(listingRepository.findById(1L)).thenReturn(Optional.of(listing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.updateListingStatus(1L, 10L, null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("Find listing or throw 404 when listing ID is not present")
    void testFindListingOrThrow_NotFound() {
        when(listingRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> listingService.getListingById(999L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
