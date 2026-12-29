package com.vendora.marketplace.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.marketplace.dto.ListingRequest;
import com.vendora.marketplace.dto.ListingResponse;
import com.vendora.marketplace.dto.ListingSort;
import com.vendora.marketplace.dto.ListingUpdateRequest;
import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingStatus;
import com.vendora.marketplace.repository.ListingRepository;

/**
 * ============================================================================
 * MARKETPLACE LISTING SERVICE LAYER
 * ============================================================================
 * 
 * ROLE & BUSINESS LOGIC:
 * ----------------------------------------------------------------------------
 * Implements catalog business rules for student item listings:
 * 1. Creation: Records listing details with inventory defaults.
 * 2. Search & Retrieval: Multi-field keyword search across active listings.
 * 3. Modifications: Validates seller ownership before update or status changes.
 * 4. Status Progression: Restricts state transitions to valid target states.
 * 5. Deletion: Enforces that only the creator seller may delete a listing.
 * ============================================================================
 */
@Service
public class ListingService {

    private final ListingRepository listingRepository;

    // Constructor injection of repository dependency
    public ListingService(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    /**
     * Creates a new marketplace listing.
     *
     * @param request Validated listing payload
     * @param authenticatedSellerId Seller ID derived from gateway authentication
     * @return Created listing response DTO
     */
    @Transactional
    public ListingResponse createListing(ListingRequest request, Long authenticatedSellerId) {
        Listing listing = new Listing();

        listing.setTitle(request.getTitle().trim());
        listing.setDescription(request.getDescription());
        listing.setPrice(request.getPrice());
        listing.setQuantity(request.getQuantity() != null && request.getQuantity() > 0 ? request.getQuantity() : 1);
        listing.setCategory(request.getCategory());
        listing.setCondition(request.getCondition());
        listing.setStatus(ListingStatus.AVAILABLE);

        // Derive seller ID from trusted authenticated user context or payload fallback
        listing.setSellerId(authenticatedSellerId != null ? authenticatedSellerId : request.getSellerId());
        listing.setImageUrl(request.getImageUrl());

        Listing savedListing = listingRepository.save(listing);
        return mapToResponse(savedListing);
    }

    /**
     * Retrieves available listings on campus, one page at a time.
     *
     * @param category Only this category, or null for all
     * @param sort Order of the results
     * @param page Page number, starting at 0
     * @param size Listings per page (at most 100)
     * @return One page of available listings
     */
    @Transactional(readOnly = true)
    public Page<ListingResponse> getAllListings(ListingCategory category, ListingSort sort, int page, int size) {
        return browse("", category, sort, page, size);
    }

    /**
     * Retrieves listing by its primary key ID.
     *
     * @param id Listing ID
     * @return Detailed listing response
     */
    @Transactional(readOnly = true)
    public ListingResponse getListingById(Long id) {
        Listing listing = findListingOrThrow(id);
        return mapToResponse(listing);
    }

    /**
     * Retrieves all listings created by a specific seller.
     *
     * @param sellerId Seller user ID
     * @return List of seller listings
     */
    @Transactional(readOnly = true)
    public List<ListingResponse> getListingsBySeller(Long sellerId) {
        return listingRepository.findBySellerId(sellerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Searches available listings across title, description, and category.
     *
     * @param keyword Search query string
     * @param category Only this category, or null for all
     * @param sort Order of the results
     * @param page Page number, starting at 0
     * @param size Listings per page (at most 100)
     * @return One page of matching listings
     */
    @Transactional(readOnly = true)
    public Page<ListingResponse> searchListings(
            String keyword, ListingCategory category, ListingSort sort, int page, int size) {
        // Enforce non-empty search keyword
        if (keyword == null || keyword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search keyword cannot be empty");
        }

        return browse(keyword.trim(), category, sort, page, size);
    }

    private Page<ListingResponse> browse(String keyword, ListingCategory category, ListingSort sort, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), sort.toSort());
        return listingRepository.browse(keyword, category, pageRequest).map(this::mapToResponse);
    }

    /**
     * Filters available listings by category.
     *
     * @param category Listing category enum
     * @return List of listings matching category
     */
    @Transactional(readOnly = true)
    public List<ListingResponse> getListingsByCategory(ListingCategory category) {
        return listingRepository.findByCategoryAndStatus(
                        category,
                        ListingStatus.AVAILABLE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Updates an existing listing (restricted to listing owner).
     *
     * @param listingId Listing ID
     * @param sellerId Current seller ID
     * @param request Update details
     * @return Updated listing response
     */
    @Transactional
    public ListingResponse updateListing(
            Long listingId,
            Long sellerId,
            ListingUpdateRequest request) {

        Listing listing = findListingOrThrow(listingId);

        // Security check: Only the seller may edit the listing
        verifyOwnership(listing, sellerId);

        // Only AVAILABLE listings can be updated
        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only available listings can be updated");
        }

        listing.setTitle(request.getTitle().trim());
        listing.setDescription(request.getDescription());
        listing.setPrice(request.getPrice());
        if (request.getQuantity() != null && request.getQuantity() > 0) {
            listing.setQuantity(request.getQuantity());
        }
        listing.setCategory(request.getCategory());
        listing.setCondition(request.getCondition());
        listing.setImageUrl(request.getImageUrl());

        Listing updatedListing = listingRepository.save(listing);
        return mapToResponse(updatedListing);
    }

    /**
     * Changes listing lifecycle status.
     *
     * @param listingId Listing ID
     * @param sellerId Current seller ID
     * @param newStatus Target status
     * @return Updated listing response
     */
    @Transactional
    public ListingResponse updateListingStatus(
            Long listingId,
            Long sellerId,
            ListingStatus newStatus) {

        Listing listing = findListingOrThrow(listingId);

        verifyOwnership(listing, sellerId);

        // If listing is not AVAILABLE, the only allowed status transition is to REMOVED
        if (listing.getStatus() != ListingStatus.AVAILABLE && newStatus != ListingStatus.REMOVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only available listings can change status");
        }

        // Validate permitted target status values
        if (newStatus != ListingStatus.AVAILABLE
                && newStatus != ListingStatus.RESERVED
                && newStatus != ListingStatus.SOLD
                && newStatus != ListingStatus.REMOVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status transition");
        }

        listing.setStatus(newStatus);
        Listing updatedListing = listingRepository.save(listing);
        return mapToResponse(updatedListing);
    }

    /**
     * Deletes a listing from the catalog.
     *
     * @param listingId Listing ID
     * @param sellerId Current seller ID
     */
    @Transactional
    public void deleteListing(Long listingId, Long sellerId) {
        Listing listing = findListingOrThrow(listingId);
        verifyOwnership(listing, sellerId);
        listingRepository.delete(listing);
    }

    // ========================================================================
    // HELPER METHODS
    // ========================================================================

    /**
     * Locates listing by ID or throws 404 NOT_FOUND.
     */
    public Listing findListingOrThrow(Long listingId) {
        return listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Listing not found with ID: " + listingId));
    }

    /**
     * Verifies that the seller ID matches the listing owner.
     */
    private void verifyOwnership(Listing listing, Long sellerId) {
        if (!listing.getSellerId().equals(sellerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to modify this listing");
        }
    }

    /**
     * Maps database Listing entity into a clean ListingResponse DTO.
     */
    public ListingResponse mapToResponse(Listing listing) {
        ListingResponse response = new ListingResponse();
        response.setId(listing.getId());
        response.setTitle(listing.getTitle());
        response.setDescription(listing.getDescription());
        response.setPrice(listing.getPrice());
        response.setQuantity(listing.getQuantity());
        response.setCategory(listing.getCategory());
        response.setCondition(listing.getCondition());
        response.setStatus(listing.getStatus());
        response.setSellerId(listing.getSellerId());
        response.setImageUrl(listing.getImageUrl());
        response.setCreatedAt(listing.getCreatedAt());
        response.setUpdatedAt(listing.getUpdatedAt());
        return response;
    }
}
