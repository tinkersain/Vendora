package com.vendora.marketplace.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.vendora.marketplace.entity.Listing;
import com.vendora.marketplace.entity.ListingCategory;
import com.vendora.marketplace.entity.ListingStatus;

/**
 * ============================================================================
 * LISTING SPRING DATA JPA REPOSITORY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Data access layer for the 'listings' MySQL database table. Provides automatic
 * query generation and custom JPQL keyword search.
 * ============================================================================
 */
@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {

    // Retrieve active listings by status (e.g. AVAILABLE)
    List<Listing> findByStatus(ListingStatus status);

    // Filter listings by category and status
    List<Listing> findByCategoryAndStatus(
            ListingCategory category,
            ListingStatus status);

    // Retrieve listings posted by a specific seller
    List<Listing> findBySellerId(Long sellerId);

    // Retrieve listings matching title keyword
    List<Listing> findByTitleContainingIgnoreCase(String keyword);

    // Retrieve listings matching title or description keyword
    List<Listing> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);

    // Full-text search across listing title, description, and string-cast category
    @Query("SELECT l FROM Listing l WHERE " +
           "LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(CAST(l.category AS string)) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Listing> searchListingsAcrossFields(@Param("keyword") String keyword);

    // Retrieve seller listings filtered by status
    List<Listing> findBySellerIdAndStatus(
            Long sellerId,
            ListingStatus status);
}
