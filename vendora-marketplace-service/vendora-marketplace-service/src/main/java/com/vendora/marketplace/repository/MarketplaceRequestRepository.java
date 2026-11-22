package com.vendora.marketplace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.marketplace.entity.MarketplaceRequest;

/**
 * ============================================================================
 * MARKETPLACE PURCHASE REQUEST JPA REPOSITORY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Data access layer for the 'marketplace_requests' MySQL database table.
 * ============================================================================
 */
@Repository
public interface MarketplaceRequestRepository extends JpaRepository<MarketplaceRequest, Long> {

    // Retrieve all buyer purchase requests submitted for a specific listing
    List<MarketplaceRequest> findByListingId(Long listingId);

    // Retrieve all purchase requests created by a specific buyer
    List<MarketplaceRequest> findByBuyerId(Long buyerId);
}
