package com.vendora.marketplace.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.vendora.marketplace.dto.ListingRequest;
import com.vendora.marketplace.dto.ListingResponse;
import com.vendora.marketplace.dto.ListingUpdateRequest;
import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingStatus;
import com.vendora.marketplace.service.ListingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * ============================================================================
 * MARKETPLACE LISTING REST CONTROLLER
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Exposes RESTful HTTP endpoints under `/api/listings` for managing campus
 * marketplace items: creating, browsing, filtering, updating, and deleting listings.
 * ============================================================================
 */
@RestController
@RequestMapping("/api/listings")
@Tag(name = "Marketplace Listing Controller", description = "Endpoints for creating and browsing campus marketplace listings")
public class ListingController {

    private final ListingService listingService;

    // Constructor injection of service dependency
    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    /**
     * POST /api/listings
     * Creates a new marketplace listing using the authenticated user ID as seller.
     */
    @Operation(summary = "Create a new listing (Uses login token to assign seller)")
    @PostMapping
    public ResponseEntity<ListingResponse> createListing(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long authenticatedUserId,
            @Valid @RequestBody ListingRequest request) {

        ListingResponse response = listingService.createListing(request, authenticatedUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/listings
     * Returns all active/available listings on the marketplace.
     */
    @Operation(summary = "Get all available marketplace listings")
    @GetMapping
    public ResponseEntity<List<ListingResponse>> getAllListings() {
        return ResponseEntity.ok(listingService.getAllListings());
    }

    /**
     * GET /api/listings/{id}
     * Returns details of a specific listing by its database primary key.
     */
    @Operation(summary = "Get listing by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getListingById(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.getListingById(id));
    }

    /**
     * GET /api/listings/seller/{sellerId}
     * Returns all listings created by a specific student seller.
     */
    @Operation(summary = "Get listings by seller ID")
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<ListingResponse>> getListingsBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(listingService.getListingsBySeller(sellerId));
    }

    /**
     * GET /api/listings/search
     * Full-text search across listing titles, descriptions, and categories.
     */
    @Operation(summary = "Search listings by keyword across title, description, and category")
    @GetMapping("/search")
    public ResponseEntity<List<ListingResponse>> searchListings(@RequestParam String keyword) {
        return ResponseEntity.ok(listingService.searchListings(keyword));
    }

    /**
     * GET /api/listings/category/{category}
     * Filters available listings by category (e.g. BOOKS, ELECTRONICS).
     */
    @Operation(summary = "Filter listings by domain category")
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ListingResponse>> getListingsByCategory(
            @PathVariable ListingCategory category) {
        return ResponseEntity.ok(listingService.getListingsByCategory(category));
    }

    /**
     * PUT /api/listings/{id}
     * Updates an existing available listing (only the original seller may update).
     */
    @Operation(summary = "Update an existing listing by its ID")
    @PutMapping("/{id}")
    public ResponseEntity<ListingResponse> updateListing(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerSellerId,
            @Parameter(hidden = true) @RequestParam(value = "sellerId", required = false) Long paramSellerId,
            @Valid @RequestBody ListingUpdateRequest request) {

        Long effectiveSellerId = headerSellerId != null ? headerSellerId : paramSellerId;
        return ResponseEntity.ok(listingService.updateListing(id, effectiveSellerId, request));
    }

    /**
     * PATCH /api/listings/{id}/status
     * Changes listing status (e.g. AVAILABLE -> RESERVED or SOLD).
     */
    @Operation(summary = "Update listing status (AVAILABLE, RESERVED, SOLD, REMOVED)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ListingResponse> updateListingStatus(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerSellerId,
            @Parameter(hidden = true) @RequestParam(value = "sellerId", required = false) Long paramSellerId,
            @RequestParam ListingStatus status) {

        Long effectiveSellerId = headerSellerId != null ? headerSellerId : paramSellerId;
        return ResponseEntity.ok(listingService.updateListingStatus(id, effectiveSellerId, status));
    }

    /**
     * DELETE /api/listings/{id}
     * Deletes a listing from the marketplace.
     */
    @Operation(summary = "Delete an existing listing by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteListing(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerSellerId,
            @Parameter(hidden = true) @RequestParam(value = "sellerId", required = false) Long paramSellerId) {

        Long effectiveSellerId = headerSellerId != null ? headerSellerId : paramSellerId;
        listingService.deleteListing(id, effectiveSellerId);

        return ResponseEntity.noContent().build();
    }
}
