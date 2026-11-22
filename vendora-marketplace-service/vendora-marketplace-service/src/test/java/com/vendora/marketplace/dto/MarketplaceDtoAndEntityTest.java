package com.vendora.marketplace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingCondition;
import com.vendora.marketplace.entity.ListingStatus;
import com.vendora.marketplace.entity.MarketplaceRequest;
import com.vendora.marketplace.entity.MarketplaceRequestStatus;

/**
 * ============================================================================
 * MARKETPLACE DTO & ENTITY TEST SUITE
 * ============================================================================
 * 
 * Verifies Marketplace entities, DTOs, lifecycle callbacks, and domain enums.
 * ============================================================================
 */
class MarketplaceDtoAndEntityTest {

    @Test
    @DisplayName("Listing entity and DTO tests")
    void testListingEntityAndDtos() {
        Listing listing = new Listing();
        listing.setId(1L);
        listing.setTitle("Desk Lamp");
        listing.setDescription("LED desk lamp with dimmer");
        listing.setPrice(BigDecimal.valueOf(250.00));
        listing.setQuantity(2);
        listing.setCategory(ListingCategory.ELECTRONICS);
        listing.setCondition(ListingCondition.LIKE_NEW);
        listing.setStatus(ListingStatus.AVAILABLE);
        listing.setSellerId(5L);
        listing.setImageUrl("http://lamp.jpg");
        listing.setCreatedAt(LocalDateTime.now());
        listing.setUpdatedAt(LocalDateTime.now());

        assertEquals(1L, listing.getId());
        assertEquals("Desk Lamp", listing.getTitle());
        assertEquals("LED desk lamp with dimmer", listing.getDescription());
        assertEquals(BigDecimal.valueOf(250.00), listing.getPrice());
        assertEquals(2, listing.getQuantity());
        assertEquals(ListingCategory.ELECTRONICS, listing.getCategory());
        assertEquals(ListingCondition.LIKE_NEW, listing.getCondition());
        assertEquals(ListingStatus.AVAILABLE, listing.getStatus());
        assertEquals(5L, listing.getSellerId());
        assertEquals("http://lamp.jpg", listing.getImageUrl());
        assertNotNull(listing.getCreatedAt());
        assertNotNull(listing.getUpdatedAt());

        ListingRequest req = new ListingRequest();
        req.setTitle("Desk Lamp");
        req.setDescription("LED");
        req.setPrice(BigDecimal.valueOf(250.00));
        req.setQuantity(2);
        req.setCategory(ListingCategory.ELECTRONICS);
        req.setCondition(ListingCondition.LIKE_NEW);
        req.setImageUrl("http://lamp.jpg");
        req.setSellerId(5L);

        assertEquals("Desk Lamp", req.getTitle());
        assertEquals("LED", req.getDescription());
        assertEquals(BigDecimal.valueOf(250.00), req.getPrice());
        assertEquals(2, req.getQuantity());
        assertEquals(ListingCategory.ELECTRONICS, req.getCategory());
        assertEquals(ListingCondition.LIKE_NEW, req.getCondition());
        assertEquals("http://lamp.jpg", req.getImageUrl());
        assertEquals(5L, req.getSellerId());

        ListingUpdateRequest updateReq = new ListingUpdateRequest();
        updateReq.setTitle("Updated Title");
        updateReq.setDescription("Updated Desc");
        updateReq.setPrice(BigDecimal.valueOf(300.00));
        updateReq.setQuantity(1);
        updateReq.setCategory(ListingCategory.OTHER);
        updateReq.setCondition(ListingCondition.FAIR);
        updateReq.setImageUrl("http://updated.jpg");

        assertEquals("Updated Title", updateReq.getTitle());
        assertEquals("Updated Desc", updateReq.getDescription());
        assertEquals(BigDecimal.valueOf(300.00), updateReq.getPrice());
        assertEquals(1, updateReq.getQuantity());
        assertEquals(ListingCategory.OTHER, updateReq.getCategory());
        assertEquals(ListingCondition.FAIR, updateReq.getCondition());
        assertEquals("http://updated.jpg", updateReq.getImageUrl());

        LocalDateTime now = LocalDateTime.now();
        ListingResponse resp = new ListingResponse();
        resp.setId(1L);
        resp.setTitle("Desk Lamp");
        resp.setDescription("LED");
        resp.setPrice(BigDecimal.valueOf(250.00));
        resp.setQuantity(2);
        resp.setCategory(ListingCategory.ELECTRONICS);
        resp.setCondition(ListingCondition.LIKE_NEW);
        resp.setStatus(ListingStatus.AVAILABLE);
        resp.setSellerId(5L);
        resp.setImageUrl("http://lamp.jpg");
        resp.setCreatedAt(now);
        resp.setUpdatedAt(now);

        assertEquals(1L, resp.getId());
        assertEquals("Desk Lamp", resp.getTitle());
        assertEquals("LED", resp.getDescription());
        assertEquals(BigDecimal.valueOf(250.00), resp.getPrice());
        assertEquals(2, resp.getQuantity());
        assertEquals(ListingCategory.ELECTRONICS, resp.getCategory());
        assertEquals(ListingCondition.LIKE_NEW, resp.getCondition());
        assertEquals(ListingStatus.AVAILABLE, resp.getStatus());
        assertEquals(5L, resp.getSellerId());
        assertEquals("http://lamp.jpg", resp.getImageUrl());
        assertEquals(now, resp.getCreatedAt());
        assertEquals(now, resp.getUpdatedAt());
    }

    @Test
    @DisplayName("Listing entity lifecycle callbacks with all null and boundary branches")
    void testListingLifecycle() {
        // Case 1: Null status and null quantity
        Listing l1 = new Listing();
        l1.onCreate();
        assertEquals(ListingStatus.AVAILABLE, l1.getStatus());
        assertEquals(1, l1.getQuantity());
        assertNotNull(l1.getCreatedAt());
        assertNotNull(l1.getUpdatedAt());

        // Case 2: Pre-set status, and zero quantity (quantity <= 0 branch)
        Listing l2 = new Listing();
        l2.setStatus(ListingStatus.RESERVED);
        l2.setQuantity(0);
        l2.onCreate();
        assertEquals(ListingStatus.RESERVED, l2.getStatus());
        assertEquals(1, l2.getQuantity());

        // Case 3: Negative quantity
        Listing l3 = new Listing();
        l3.setQuantity(-5);
        l3.onCreate();
        assertEquals(1, l3.getQuantity());

        // Case 4: Positive quantity (> 0 branch)
        Listing l4 = new Listing();
        l4.setQuantity(10);
        l4.onCreate();
        assertEquals(10, l4.getQuantity());

        // onUpdate callback
        l1.onUpdate();
        assertNotNull(l1.getUpdatedAt());
    }

    @Test
    @DisplayName("MarketplaceRequest entity and DTO tests with all null and boundary branches")
    void testMarketplaceRequestEntitiesAndDtos() {
        LocalDateTime now = LocalDateTime.now();
        MarketplaceRequest req = new MarketplaceRequest();
        req.setId(100L);
        req.setListingId(1L);
        req.setBuyerId(20L);
        req.setRequestedQuantity(2);
        req.setMessage("Can pick up today");
        req.setStatus(MarketplaceRequestStatus.PENDING);
        req.setCreatedAt(now);
        req.setUpdatedAt(now);

        assertEquals(100L, req.getId());
        assertEquals(1L, req.getListingId());
        assertEquals(20L, req.getBuyerId());
        assertEquals(2, req.getRequestedQuantity());
        assertEquals("Can pick up today", req.getMessage());
        assertEquals(MarketplaceRequestStatus.PENDING, req.getStatus());
        assertEquals(now, req.getCreatedAt());
        assertEquals(now, req.getUpdatedAt());

        // Lifecycle callbacks - Case 1: Null status and null requestedQuantity
        MarketplaceRequest r1 = new MarketplaceRequest();
        r1.onCreate();
        assertNotNull(r1.getCreatedAt());
        assertNotNull(r1.getUpdatedAt());
        assertEquals(MarketplaceRequestStatus.PENDING, r1.getStatus());
        assertEquals(1, r1.getRequestedQuantity());

        // Case 2: Pre-set status, and zero requestedQuantity
        MarketplaceRequest r2 = new MarketplaceRequest();
        r2.setStatus(MarketplaceRequestStatus.ACCEPTED);
        r2.setRequestedQuantity(0);
        r2.onCreate();
        assertEquals(MarketplaceRequestStatus.ACCEPTED, r2.getStatus());
        assertEquals(1, r2.getRequestedQuantity());

        // Case 3: Positive requestedQuantity
        MarketplaceRequest r3 = new MarketplaceRequest();
        r3.setRequestedQuantity(4);
        r3.onCreate();
        assertEquals(4, r3.getRequestedQuantity());

        // onUpdate callback
        r1.onUpdate();
        assertNotNull(r1.getUpdatedAt());

        MarketplaceRequestCreateDto createDto = new MarketplaceRequestCreateDto(1, "Pick up now");
        assertEquals(1, createDto.getRequestedQuantity());
        assertEquals("Pick up now", createDto.getMessage());
        createDto.setRequestedQuantity(2);
        createDto.setMessage("Pick up later");
        assertEquals(2, createDto.getRequestedQuantity());
        assertEquals("Pick up later", createDto.getMessage());

        MarketplaceRequestCreateDto emptyCreateDto = new MarketplaceRequestCreateDto();
        emptyCreateDto.setRequestedQuantity(5);
        emptyCreateDto.setMessage("Hello");
        assertEquals(5, emptyCreateDto.getRequestedQuantity());
        assertEquals("Hello", emptyCreateDto.getMessage());

        MarketplaceRequestResponse resp = new MarketplaceRequestResponse(
                100L, 1L, 20L, 2, "Pick up later",
                MarketplaceRequestStatus.ACCEPTED, now, now
        );
        assertEquals(100L, resp.getId());
        assertEquals(1L, resp.getListingId());
        assertEquals(20L, resp.getBuyerId());
        assertEquals(2, resp.getRequestedQuantity());
        assertEquals("Pick up later", resp.getMessage());
        assertEquals(MarketplaceRequestStatus.ACCEPTED, resp.getStatus());
        assertEquals(now, resp.getCreatedAt());
        assertEquals(now, resp.getUpdatedAt());

        MarketplaceRequestResponse emptyResp = new MarketplaceRequestResponse();
        emptyResp.setId(101L);
        emptyResp.setListingId(2L);
        emptyResp.setBuyerId(21L);
        emptyResp.setRequestedQuantity(3);
        emptyResp.setMessage("Test");
        emptyResp.setStatus(MarketplaceRequestStatus.REJECTED);
        emptyResp.setCreatedAt(now);
        emptyResp.setUpdatedAt(now);
        assertEquals(101L, emptyResp.getId());
        assertEquals(2L, emptyResp.getListingId());
        assertEquals(21L, emptyResp.getBuyerId());
        assertEquals(3, emptyResp.getRequestedQuantity());
        assertEquals("Test", emptyResp.getMessage());
        assertEquals(MarketplaceRequestStatus.REJECTED, emptyResp.getStatus());
        assertEquals(now, emptyResp.getCreatedAt());
        assertEquals(now, emptyResp.getUpdatedAt());
    }

    @Test
    @DisplayName("Verify all enum values for ListingCategory, ListingCondition, ListingStatus, MarketplaceRequestStatus")
    void testEnums() {
        assertEquals(8, ListingCategory.values().length);
        assertEquals(ListingCategory.BOOKS, ListingCategory.valueOf("BOOKS"));
        assertEquals(ListingCategory.ELECTRONICS, ListingCategory.valueOf("ELECTRONICS"));
        assertEquals(ListingCategory.FURNITURE, ListingCategory.valueOf("FURNITURE"));
        assertEquals(ListingCategory.CLOTHING, ListingCategory.valueOf("CLOTHING"));
        assertEquals(ListingCategory.STATIONERY, ListingCategory.valueOf("STATIONERY"));
        assertEquals(ListingCategory.SPORTS, ListingCategory.valueOf("SPORTS"));
        assertEquals(ListingCategory.ACCESSORIES, ListingCategory.valueOf("ACCESSORIES"));
        assertEquals(ListingCategory.OTHER, ListingCategory.valueOf("OTHER"));

        assertEquals(5, ListingCondition.values().length);
        assertEquals(ListingCondition.NEW, ListingCondition.valueOf("NEW"));
        assertEquals(ListingCondition.LIKE_NEW, ListingCondition.valueOf("LIKE_NEW"));
        assertEquals(ListingCondition.GOOD, ListingCondition.valueOf("GOOD"));
        assertEquals(ListingCondition.FAIR, ListingCondition.valueOf("FAIR"));
        assertEquals(ListingCondition.USED, ListingCondition.valueOf("USED"));

        assertEquals(4, ListingStatus.values().length);
        assertEquals(ListingStatus.AVAILABLE, ListingStatus.valueOf("AVAILABLE"));
        assertEquals(ListingStatus.RESERVED, ListingStatus.valueOf("RESERVED"));
        assertEquals(ListingStatus.SOLD, ListingStatus.valueOf("SOLD"));
        assertEquals(ListingStatus.REMOVED, ListingStatus.valueOf("REMOVED"));

        assertEquals(4, MarketplaceRequestStatus.values().length);
        assertEquals(MarketplaceRequestStatus.PENDING, MarketplaceRequestStatus.valueOf("PENDING"));
        assertEquals(MarketplaceRequestStatus.ACCEPTED, MarketplaceRequestStatus.valueOf("ACCEPTED"));
        assertEquals(MarketplaceRequestStatus.REJECTED, MarketplaceRequestStatus.valueOf("REJECTED"));
        assertEquals(MarketplaceRequestStatus.CANCELLED, MarketplaceRequestStatus.valueOf("CANCELLED"));
    }
}
