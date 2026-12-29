package com.vendora.marketplace.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
 * MARKETPLACE PURCHASE REQUEST SERVICE LAYER
 * ============================================================================
 * 
 * ROLE & BUSINESS LOGIC:
 * ----------------------------------------------------------------------------
 * Implements buyer purchase requests and seller approval workflows:
 * 1. Purchase Request Creation:
 *    - Validates listing availability and stock sufficiency.
 *    - Prevents sellers from requesting their own items.
 * 2. Request Review:
 *    - Allows sellers to see pending buyer requests.
 * 3. Approval / Rejection:
 *    - Upon acceptance, decrements listing quantity and marks listing SOLD if 0.
 * 4. Request Cancellation:
 *    - Allows buyers to withdraw pending requests.
 * ============================================================================
 */
@Service
public class MarketplaceRequestService {

    private final MarketplaceRequestRepository requestRepository;
    private final ListingRepository listingRepository;

    // Constructor injection of repository dependencies
    public MarketplaceRequestService(
            MarketplaceRequestRepository requestRepository,
            ListingRepository listingRepository) {
        this.requestRepository = requestRepository;
        this.listingRepository = listingRepository;
    }

    /**
     * Buyer submits a purchase request for a listing.
     *
     * @param listingId Target listing ID
     * @param buyerId Buyer user ID
     * @param dto Request payload with quantity and message
     * @return Created request response DTO
     */
    @Transactional
    public MarketplaceRequestResponse createRequest(
            Long listingId, Long buyerId, MarketplaceRequestCreateDto dto) {

        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing not found with ID: " + listingId));

        // Listing must be currently AVAILABLE
        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Listing is not currently available for requests");
        }

        // Sellers cannot purchase their own listing
        if (listing.getSellerId().equals(buyerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "You cannot submit a request for your own listing");
        }

        // Requested quantity cannot exceed available stock
        if (dto.getRequestedQuantity() > listing.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity (" + dto.getRequestedQuantity()
                            + ") exceeds available quantity (" + listing.getQuantity() + ")");
        }

        MarketplaceRequest request = new MarketplaceRequest();
        request.setListingId(listingId);
        request.setBuyerId(buyerId);
        request.setRequestedQuantity(dto.getRequestedQuantity());
        request.setMessage(dto.getMessage());
        request.setStatus(MarketplaceRequestStatus.PENDING);

        MarketplaceRequest saved = requestRepository.save(request);
        return mapToResponse(saved, listing);
    }

    /**
     * Seller views all requests submitted for their listing.
     *
     * @param listingId Target listing ID
     * @param sellerId Current seller user ID
     * @return List of requests for the listing
     */
    @Transactional(readOnly = true)
    public List<MarketplaceRequestResponse> getRequestsForListing(Long listingId, Long sellerId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing not found with ID: " + listingId));

        if (!listing.getSellerId().equals(sellerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You are not authorized to view requests for this listing");
        }

        return requestRepository.findByListingId(listingId)
                .stream()
                .map(request -> mapToResponse(request, listing))
                .toList();
    }

    /**
     * Buyer views all requests they created across all listings.
     *
     * @param buyerId Buyer user ID
     * @return List of buyer requests
     */
    @Transactional(readOnly = true)
    public List<MarketplaceRequestResponse> getMyRequests(Long buyerId) {
        List<MarketplaceRequest> requests = requestRepository.findByBuyerId(buyerId);

        // Load all listings with one query instead of one query per request
        Map<Long, Listing> listingsById = listingRepository
                .findAllById(requests.stream().map(MarketplaceRequest::getListingId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Listing::getId, Function.identity()));

        return requests.stream()
                .map(request -> mapToResponse(request, listingsById.get(request.getListingId())))
                .toList();
    }

    /**
     * Seller updates request status (ACCEPTED or REJECTED).
     *
     * @param requestId Target request ID
     * @param sellerId Current seller ID
     * @param newStatus Target status (ACCEPTED or REJECTED)
     * @return Updated request response DTO
     */
    @Transactional
    public MarketplaceRequestResponse updateRequestStatus(
            Long requestId, Long sellerId, MarketplaceRequestStatus newStatus) {

        // A seller can only answer yes or no; cancelling belongs to the buyer
        if (newStatus != MarketplaceRequestStatus.ACCEPTED && newStatus != MarketplaceRequestStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status must be either ACCEPTED or REJECTED");
        }

        MarketplaceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Request not found with ID: " + requestId));

        Listing listing = listingRepository.findById(request.getListingId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Listing not found with ID: " + request.getListingId()));

        // Security check: Only the seller of the listing can accept/reject requests
        if (!listing.getSellerId().equals(sellerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You are not authorized to respond to this request");
        }

        // Only PENDING requests can be updated
        if (request.getStatus() != MarketplaceRequestStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only pending requests can be updated");
        }

        // If accepting, decrement listing inventory and check stock sufficiency
        if (newStatus == MarketplaceRequestStatus.ACCEPTED) {
            if (listing.getStatus() != ListingStatus.AVAILABLE || listing.getQuantity() < request.getRequestedQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Not enough quantity available to accept this request");
            }

            int remaining = listing.getQuantity() - request.getRequestedQuantity();
            listing.setQuantity(remaining);
            if (remaining == 0) {
                listing.setStatus(ListingStatus.SOLD);
            }
            listingRepository.save(listing);
        }

        request.setStatus(newStatus);
        MarketplaceRequest saved = requestRepository.save(request);
        return mapToResponse(saved, listing);
    }

    /**
     * Buyer cancels their own pending purchase request.
     *
     * @param requestId Target request ID
     * @param buyerId Current buyer ID
     * @return Cancelled request response DTO
     */
    @Transactional
    public MarketplaceRequestResponse cancelRequest(Long requestId, Long buyerId) {
        MarketplaceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Request not found with ID: " + requestId));

        // Security check: Only the buyer can cancel their own request
        if (!request.getBuyerId().equals(buyerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You can only cancel your own requests");
        }

        // Only PENDING requests can be cancelled
        if (request.getStatus() != MarketplaceRequestStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only pending requests can be cancelled");
        }

        request.setStatus(MarketplaceRequestStatus.CANCELLED);
        MarketplaceRequest saved = requestRepository.save(request);
        return mapToResponse(saved, listingRepository.findById(request.getListingId()).orElse(null));
    }

    /**
     * Converts a database MarketplaceRequest entity into a response DTO.
     * The listing is null when it was deleted.
     */
    private MarketplaceRequestResponse mapToResponse(MarketplaceRequest request, Listing listing) {
        MarketplaceRequestResponse response = new MarketplaceRequestResponse(
                request.getId(),
                request.getListingId(),
                request.getBuyerId(),
                request.getRequestedQuantity(),
                request.getMessage(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
        if (listing != null) {
            response.setListingTitle(listing.getTitle());
            response.setListingPrice(listing.getPrice());
            response.setSellerId(listing.getSellerId());
        }
        return response;
    }
}
