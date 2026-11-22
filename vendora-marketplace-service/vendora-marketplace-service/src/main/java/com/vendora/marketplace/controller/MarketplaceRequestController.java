package com.vendora.marketplace.controller;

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

import com.vendora.marketplace.dto.MarketplaceRequestCreateDto;
import com.vendora.marketplace.dto.MarketplaceRequestResponse;
import com.vendora.marketplace.entity.MarketplaceRequestStatus;
import com.vendora.marketplace.service.MarketplaceRequestService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * ============================================================================
 * MARKETPLACE PURCHASE REQUEST REST CONTROLLER
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Exposes RESTful HTTP endpoints for buyers submitting purchase requests for
 * marketplace listings and sellers approving or rejecting requests.
 * ============================================================================
 */
@RestController
@RequestMapping("/api/listings")
@Tag(name = "Marketplace Request Controller", description = "Endpoints for buyer purchase requests and seller approval workflows")
public class MarketplaceRequestController {

    private final MarketplaceRequestService requestService;

    // Constructor injection of service dependency
    public MarketplaceRequestController(MarketplaceRequestService requestService) {
        this.requestService = requestService;
    }

    /**
     * POST /api/listings/{listingId}/requests
     * Buyer submits a purchase request for a listing.
     */
    @Operation(summary = "Buyer submits request for a listing (Uses login token)")
    @PostMapping("/{listingId}/requests")
    public ResponseEntity<MarketplaceRequestResponse> createRequest(
            @PathVariable Long listingId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerBuyerId,
            @Parameter(hidden = true) @RequestParam(value = "buyerId", required = false) Long paramBuyerId,
            @Valid @RequestBody MarketplaceRequestCreateDto dto) {

        Long effectiveBuyerId = headerBuyerId != null ? headerBuyerId : paramBuyerId;
        MarketplaceRequestResponse response = requestService.createRequest(listingId, effectiveBuyerId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/listings/{listingId}/requests
     * Seller views all requests submitted for their listing.
     */
    @Operation(summary = "Seller views requests for their listing")
    @GetMapping("/{listingId}/requests")
    public ResponseEntity<List<MarketplaceRequestResponse>> getRequestsForListing(
            @PathVariable Long listingId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerSellerId,
            @Parameter(hidden = true) @RequestParam(value = "sellerId", required = false) Long paramSellerId) {

        Long effectiveSellerId = headerSellerId != null ? headerSellerId : paramSellerId;
        return ResponseEntity.ok(requestService.getRequestsForListing(listingId, effectiveSellerId));
    }

    /**
     * GET /api/listings/requests/my
     * Buyer views all requests they have created across all listings.
     */
    @Operation(summary = "Buyer views all requests they created")
    @GetMapping("/requests/my")
    public ResponseEntity<List<MarketplaceRequestResponse>> getMyRequests(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerBuyerId,
            @Parameter(hidden = true) @RequestParam(value = "buyerId", required = false) Long paramBuyerId) {

        Long effectiveBuyerId = headerBuyerId != null ? headerBuyerId : paramBuyerId;
        return ResponseEntity.ok(requestService.getMyRequests(effectiveBuyerId));
    }

    /**
     * PATCH /api/listings/requests/{requestId}/status
     * Seller updates request status (ACCEPTED or REJECTED).
     */
    @Operation(summary = "Seller updates request status (ACCEPTED, REJECTED)")
    @PatchMapping("/requests/{requestId}/status")
    public ResponseEntity<MarketplaceRequestResponse> updateRequestStatus(
            @PathVariable Long requestId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerSellerId,
            @Parameter(hidden = true) @RequestParam(value = "sellerId", required = false) Long paramSellerId,
            @RequestParam MarketplaceRequestStatus status) {

        Long effectiveSellerId = headerSellerId != null ? headerSellerId : paramSellerId;
        return ResponseEntity.ok(requestService.updateRequestStatus(requestId, effectiveSellerId, status));
    }

    /**
     * PATCH /api/listings/requests/{requestId}/cancel
     * Buyer cancels their own pending purchase request.
     */
    @Operation(summary = "Buyer cancels their request")
    @PatchMapping("/requests/{requestId}/cancel")
    public ResponseEntity<MarketplaceRequestResponse> cancelRequest(
            @PathVariable Long requestId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerBuyerId,
            @Parameter(hidden = true) @RequestParam(value = "buyerId", required = false) Long paramBuyerId) {

        Long effectiveBuyerId = headerBuyerId != null ? headerBuyerId : paramBuyerId;
        return ResponseEntity.ok(requestService.cancelRequest(requestId, effectiveBuyerId));
    }
}
