package com.vendora.scrap.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.scrap.dto.ScrapAssignmentDto;
import com.vendora.scrap.dto.ScrapRequestDto;
import com.vendora.scrap.dto.ScrapResponseDto;
import com.vendora.scrap.entity.ScrapRequest;
import com.vendora.scrap.entity.ScrapStatus;
import com.vendora.scrap.repository.ScrapRepository;

/**
 * ============================================================================
 * SCRAP SERVICE LAYER
 * ============================================================================
 * 
 * ROLE & BUSINESS LOGIC:
 * ----------------------------------------------------------------------------
 * Implements core workflows for campus recyclable scrap collection:
 * 1. Request Creation: Records student scrap items, estimates, and campus location.
 * 2. Collector Assignment: Allows administrators to allocate collection staff.
 * 3. Status Lifecycle Enforcement:
 *    - ASSIGNED -> PICKUP_IN_PROGRESS -> COLLECTED -> CLOSED
 * 4. Request Cancellation: Allows owners to safely cancel PENDING requests.
 * ============================================================================
 */
@Service
@Transactional
public class ScrapService {

    private final ScrapRepository scrapRepository;

    // Constructor injection of repository dependency
    public ScrapService(ScrapRepository scrapRepository) {
        this.scrapRepository = scrapRepository;
    }

    /**
     * Creates a new scrap collection request.
     *
     * @param dto Validated request details
     * @return Created scrap request response DTO
     */
    public ScrapResponseDto createRequest(ScrapRequestDto dto) {
        ScrapRequest request = new ScrapRequest();
        request.setUserId(dto.getUserId());
        request.setMaterialType(dto.getMaterialType());
        request.setDescription(dto.getDescription());
        request.setEstimatedQuantity(dto.getEstimatedQuantity());
        request.setQuantityUnit(dto.getQuantityUnit());
        request.setPickupLocation(dto.getPickupLocation());
        request.setPreferredPickupTime(dto.getPreferredPickupTime());
        request.setStatus(ScrapStatus.PENDING);

        return mapToResponse(scrapRepository.save(request));
    }

    /**
     * Retrieves all campus scrap requests (read-only administrative view).
     *
     * @return List of all scrap requests
     */
    @Transactional(readOnly = true)
    public List<ScrapResponseDto> getAllRequests() {
        return scrapRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single scrap request by its database ID.
     *
     * @param id Scrap request ID
     * @return Scrap request response DTO
     */
    @Transactional(readOnly = true)
    public ScrapResponseDto getRequestById(Long id) {
        ScrapRequest request = findRequestOrThrow(id);
        return mapToResponse(request);
    }

    /**
     * Retrieves requests submitted by a specific user.
     *
     * @param userId Student user ID
     * @return List of user requests
     */
    @Transactional(readOnly = true)
    public List<ScrapResponseDto> getRequestsByUser(Long userId) {
        return scrapRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves requests assigned to a specific collection staff member.
     *
     * @param staffId Staff user ID
     * @return List of assigned requests
     */
    @Transactional(readOnly = true)
    public List<ScrapResponseDto> getRequestsByStaff(Long staffId) {
        return scrapRepository.findByAssignedStaffId(staffId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Assigns collection staff to a pending request.
     *
     * @param requestId Scrap request ID
     * @param dto Assignment details containing staff ID
     * @return Updated scrap response DTO
     */
    public ScrapResponseDto assignStaff(Long requestId, ScrapAssignmentDto dto) {
        ScrapRequest request = findRequestOrThrow(requestId);

        // Only PENDING requests can be assigned to collection staff
        if (request.getStatus() != ScrapStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending requests can be assigned");
        }

        request.setAssignedStaffId(dto.getAssignedStaffId());
        request.setStatus(ScrapStatus.ASSIGNED);

        return mapToResponse(scrapRepository.save(request));
    }

    /**
     * Updates collection status following the strict state transition pipeline:
     * ASSIGNED -> PICKUP_IN_PROGRESS -> COLLECTED -> CLOSED.
     *
     * @param requestId Scrap request ID
     * @param newStatus Target status
     * @return Updated scrap response DTO
     */
    public ScrapResponseDto updateStatus(Long requestId, ScrapStatus newStatus) {
        ScrapRequest request = findRequestOrThrow(requestId);
        ScrapStatus currentStatus = request.getStatus();

        // Enforce state transition rules
        boolean validTransition =
                (currentStatus == ScrapStatus.ASSIGNED && newStatus == ScrapStatus.PICKUP_IN_PROGRESS)
                || (currentStatus == ScrapStatus.PICKUP_IN_PROGRESS && newStatus == ScrapStatus.COLLECTED)
                || (currentStatus == ScrapStatus.COLLECTED && newStatus == ScrapStatus.CLOSED);

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status transition from " + currentStatus + " to " + newStatus);
        }

        request.setStatus(newStatus);
        return mapToResponse(scrapRepository.save(request));
    }

    /**
     * Cancels a pending request by the request creator.
     *
     * @param requestId Scrap request ID
     * @param userId ID of the requesting user
     * @return Cancelled scrap response DTO
     */
    public ScrapResponseDto cancelRequest(Long requestId, Long userId) {
        ScrapRequest request = findRequestOrThrow(requestId);

        // Only the owner can cancel their own request
        if (!request.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot cancel another user's request");
        }

        // Only PENDING requests can be cancelled
        if (request.getStatus() != ScrapStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending requests can be cancelled");
        }

        request.setStatus(ScrapStatus.CANCELLED);
        return mapToResponse(scrapRepository.save(request));
    }

    // ========================================================================
    // HELPER METHODS
    // ========================================================================

    /**
     * Helper to locate a request by ID or throw 404 NOT_FOUND.
     */
    private ScrapRequest findRequestOrThrow(Long id) {
        return scrapRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scrap request not found with ID: " + id));
    }

    /**
     * Converts a database ScrapRequest entity into a ScrapResponseDto.
     */
    private ScrapResponseDto mapToResponse(ScrapRequest request) {
        ScrapResponseDto dto = new ScrapResponseDto();
        dto.setId(request.getId());
        dto.setUserId(request.getUserId());
        dto.setMaterialType(request.getMaterialType());
        dto.setDescription(request.getDescription());
        dto.setEstimatedQuantity(request.getEstimatedQuantity());
        dto.setQuantityUnit(request.getQuantityUnit());
        dto.setPickupLocation(request.getPickupLocation());
        dto.setPreferredPickupTime(request.getPreferredPickupTime());
        dto.setAssignedStaffId(request.getAssignedStaffId());
        dto.setStatus(request.getStatus());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setUpdatedAt(request.getUpdatedAt());
        return dto;
    }
}
