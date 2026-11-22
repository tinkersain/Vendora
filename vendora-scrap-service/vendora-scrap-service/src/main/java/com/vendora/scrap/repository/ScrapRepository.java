package com.vendora.scrap.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.scrap.entity.ScrapRequest;
import com.vendora.scrap.entity.ScrapStatus;

/**
 * ============================================================================
 * SCRAP REQUEST JPA REPOSITORY
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Spring Data JPA repository providing CRUD and query capabilities for the
 * 'scrap_requests' MySQL database table.
 *
 * QUERY METHODS:
 * - findByUserId: Retrieve all scrap requests created by a specific student.
 * - findByAssignedStaffId: Retrieve all scrap requests assigned to a collector.
 * - findByStatus: Retrieve scrap requests matching an operational status.
 * - findByUserIdAndStatus: Filter student requests by status.
 * - findByAssignedStaffIdAndStatus: Filter staff assignments by status.
 * ============================================================================
 */
@Repository
public interface ScrapRepository extends JpaRepository<ScrapRequest, Long> {

    // Find all requests submitted by a specific user
    List<ScrapRequest> findByUserId(Long userId);

    // Find all requests assigned to a specific staff member
    List<ScrapRequest> findByAssignedStaffId(Long assignedStaffId);

    // Find all requests matching a specific status
    List<ScrapRequest> findByStatus(ScrapStatus status);

    // Find requests by user ID and specific status
    List<ScrapRequest> findByUserIdAndStatus(Long userId, ScrapStatus status);

    // Find requests by staff ID and specific status
    List<ScrapRequest> findByAssignedStaffIdAndStatus(Long assignedStaffId, ScrapStatus status);
}
