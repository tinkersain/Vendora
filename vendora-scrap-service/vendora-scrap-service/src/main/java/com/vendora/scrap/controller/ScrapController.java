package com.vendora.scrap.controller;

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
import org.springframework.web.server.ResponseStatusException;

import com.vendora.scrap.dto.ScrapAssignmentDto;
import com.vendora.scrap.dto.ScrapRequestDto;
import com.vendora.scrap.dto.ScrapResponseDto;
import com.vendora.scrap.entity.ScrapStatus;
import com.vendora.scrap.service.ScrapService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * ============================================================================
 * SCRAP COLLECTION REST CONTROLLER
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Exposes RESTful HTTP endpoints under `/api/scrap` for campus recyclable scrap
 * collection requests, collector assignment, and status tracking.
 *
 * AUTHENTICATION:
 * - Reads `X-User-Id` and `X-User-Role` headers injected by the API Gateway.
 * ============================================================================
 */
@RestController
@RequestMapping("/api/scrap")
@Tag(name = "Scrap Collection Controller", description = "Endpoints for campus recyclable scrap collection coordination")
public class ScrapController {

    private final ScrapService scrapService;

    // Constructor injection of service dependency
    public ScrapController(ScrapService scrapService) {
        this.scrapService = scrapService;
    }

    /**
     * POST /api/scrap
     * Submits a new scrap collection request for campus recycling.
     *
     * @param headerUserId User ID injected by API Gateway
     * @param dto Validated request payload
     * @return 201 CREATED with the created scrap request
     */
    @Operation(summary = "Submit a new scrap collection request (Uses login token)")
    @PostMapping
    public ResponseEntity<ScrapResponseDto> createRequest(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @Valid @RequestBody ScrapRequestDto dto) {

        // Use injected header user ID if present
        if (headerUserId != null) {
            dto.setUserId(headerUserId);
        }

        // Require valid user identity
        if (dto.getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User ID could not be identified from token");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(scrapService.createRequest(dto));
    }

    /**
     * GET /api/scrap/my
     * Retrieves all scrap requests submitted by the logged-in student.
     *
     * @param currentUserId User ID injected by API Gateway
     * @return 200 OK with list of user requests
     */
    @Operation(summary = "View my scrap collection requests (Uses login token)")
    @GetMapping("/my")
    public ResponseEntity<List<ScrapResponseDto>> getMyRequests(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {

        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User ID could not be identified from token");
        }

        return ResponseEntity.ok(scrapService.getRequestsByUser(currentUserId));
    }

    /**
     * GET /api/scrap
     * Retrieves all campus scrap requests (ADMIN, COLLECTION_STAFF, or APP_REPRESENTATIVE only).
     *
     * @param role User role injected by API Gateway
     * @return 200 OK with list of all requests
     */
    @Operation(summary = "Get all campus scrap requests (Staff/Admin only)")
    @GetMapping
    public ResponseEntity<List<ScrapResponseDto>> getAllRequests(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        // Access restricted to administrators, collection staff, and campus representatives
        if (!"ADMIN".equalsIgnoreCase(role) && !"COLLECTION_STAFF".equalsIgnoreCase(role) && !"APP_REPRESENTATIVE".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                    "Access denied. As a student, use GET /api/scrap/my to view your own scrap requests.");
        }

        return ResponseEntity.ok(scrapService.getAllRequests());
    }

    /**
     * GET /api/scrap/{id}
     * Retrieves details of a specific scrap request by ID.
     *
     * @param id Scrap request ID
     * @param currentUserId Injected user ID
     * @param role Injected user role
     * @return 200 OK with scrap request details
     */
    @Operation(summary = "Get a specific scrap request by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ScrapResponseDto> getRequestById(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        ScrapResponseDto response = scrapService.getRequestById(id);

        // Security check: Only staff/admin or the request creator may view this request
        if (!"ADMIN".equalsIgnoreCase(role) && !"COLLECTION_STAFF".equalsIgnoreCase(role) && !"APP_REPRESENTATIVE".equalsIgnoreCase(role)
                && (currentUserId == null || !currentUserId.equals(response.getUserId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to view this scrap request");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/scrap/user/{userId}
     * Retrieves scrap requests created by a specific user (staff/admin only).
     *
     * @param userId Target user ID
     * @param role Injected user role
     * @return 200 OK with list of matching requests
     */
    @Operation(summary = "Get requests submitted by a specific user (Admin / Staff only)")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ScrapResponseDto>> getRequestsByUser(
            @PathVariable Long userId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        if (!"ADMIN".equalsIgnoreCase(role) && !"COLLECTION_STAFF".equalsIgnoreCase(role) && !"APP_REPRESENTATIVE".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                    "Access denied. As a student, please use GET /api/scrap/my to view your own requests.");
        }

        return ResponseEntity.ok(scrapService.getRequestsByUser(userId));
    }

    /**
     * GET /api/scrap/staff/{staffId}
     * Retrieves scrap requests assigned to a specific collector (staff/admin only).
     *
     * @param staffId Staff user ID
     * @param role Injected user role
     * @return 200 OK with list of assigned requests
     */
    @Operation(summary = "Get requests assigned to a staff member (Admin / Staff only)")
    @GetMapping("/staff/{staffId}")
    public ResponseEntity<List<ScrapResponseDto>> getRequestsByStaff(
            @PathVariable Long staffId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        if (!"ADMIN".equalsIgnoreCase(role) && !"COLLECTION_STAFF".equalsIgnoreCase(role) && !"APP_REPRESENTATIVE".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, 
                    "Access denied. Only collection staff and administrators can view staff assignments.");
        }

        return ResponseEntity.ok(scrapService.getRequestsByStaff(staffId));
    }

    /**
     * PATCH /api/scrap/{id}/assign
     * Assigns collection staff to a pending request (ADMIN only).
     *
     * @param id Scrap request ID
     * @param role Injected user role
     * @param dto Validated assignment DTO
     * @return 200 OK with updated scrap request
     */
    @Operation(summary = "Assign collection staff to a request (Requires ADMIN role)")
    @PatchMapping("/{id}/assign")
    public ResponseEntity<ScrapResponseDto> assignStaff(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role,
            @Valid @RequestBody ScrapAssignmentDto dto) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can assign collection staff");
        }

        return ResponseEntity.ok(scrapService.assignStaff(id, dto));
    }

    /**
     * PATCH /api/scrap/{id}/status
     * Updates collection status (COLLECTION_STAFF or ADMIN only).
     *
     * @param id Scrap request ID
     * @param staffId Injected staff ID
     * @param role Injected user role
     * @param status Target status
     * @return 200 OK with updated scrap request
     */
    @Operation(summary = "Update request status (COLLECTION_STAFF or ADMIN only)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ScrapResponseDto> updateStatus(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long staffId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role,
            @RequestParam ScrapStatus status) {

        if (!"ADMIN".equalsIgnoreCase(role) && !"COLLECTION_STAFF".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only collection staff or administrators can update pickup status");
        }

        return ResponseEntity.ok(scrapService.updateStatus(id, status));
    }

    /**
     * PATCH /api/scrap/{id}/cancel
     * Cancels a pending scrap request.
     *
     * @param id Scrap request ID
     * @param headerUserId User ID from gateway header
     * @param paramUserId User ID fallback query parameter
     * @return 200 OK with cancelled request
     */
    @Operation(summary = "Cancel a scrap request")
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ScrapResponseDto> cancelRequest(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @Parameter(hidden = true) @RequestParam(value = "userId", required = false) Long paramUserId) {

        Long effectiveUserId = headerUserId != null ? headerUserId : paramUserId;
        return ResponseEntity.ok(scrapService.cancelRequest(id, effectiveUserId));
    }
}
