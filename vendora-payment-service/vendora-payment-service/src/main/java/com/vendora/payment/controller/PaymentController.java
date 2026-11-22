package com.vendora.payment.controller;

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

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.vendora.payment.dto.PaymentRequest;
import com.vendora.payment.dto.PaymentResponse;
import com.vendora.payment.entity.PaymentStatus;
import com.vendora.payment.service.PaymentService;

/**
 * ============================================================================
 * PAYMENT REST CONTROLLER
 * ============================================================================
 * Exposes RESTful HTTP endpoints for campus payments and transaction queries.
 *
 * Concepts for Beginners:
 * - @RestController: Combines @Controller and @ResponseBody, returning JSON directly.
 * - @RequestMapping("/api/payments"): Base URL prefix for all endpoints in this controller.
 * - @RequestHeader("X-User-Id"): Reads security headers forwarded from the API Gateway
 *   after validating the user's JWT token.
 * - Idempotency-Key Header: Client can send an optional header (e.g. VEN-ORD-101) to
 *   prevent duplicate charges on retried network requests.
 * - Role-Based Access Control (RBAC): Inspects "X-User-Role" to ensure only admins or
 *   the transaction owner can access sensitive records.
 * ============================================================================
 */
@Tag(name = "Payment Controller", description = "Endpoints for managing campus marketplace and service payments")
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * Constructor injection of the PaymentService bean.
     */
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * 1. Create simulated payment transaction (Idempotency supported)
     * POST /api/payments
     */
    @Operation(summary = "Initiate a new payment transaction (Uses login token to assign buyer)")
    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long headerBuyerId,
            @Parameter(description = "Optional idempotency key to prevent double charge (e.g. VEN-ORD-101)", required = false)
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody PaymentRequest request) {

        // If the API Gateway forwarded the authenticated buyer's ID in the header, inject it into request
        if (headerBuyerId != null) {
            request.setBuyerId(headerBuyerId);
        }

        // Reject if neither token header nor body supplied a valid buyer ID
        if (request.getBuyerId() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Buyer ID could not be identified from token");
        }

        // If client provided Idempotency-Key header and request body had none, populate it
        if (idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank() && request.getIdempotencyKey() == null) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        // Return HTTP 201 Created with the saved payment response
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.createPayment(request));
    }

    /**
     * 2. View my payment history (current logged-in user as buyer)
     * GET /api/payments/my
     */
    @Operation(summary = "View my payment history as buyer (Uses login token)")
    @GetMapping("/my")
    public ResponseEntity<List<PaymentResponse>> getMyPayments(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {

        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User ID could not be identified from token");
        }

        return ResponseEntity.ok(paymentService.getPaymentsByBuyer(currentUserId));
    }

    /**
     * 3. View payments received as seller (current logged-in user)
     * GET /api/payments/my/received
     */
    @Operation(summary = "View payments received as seller (Uses login token)")
    @GetMapping("/my/received")
    public ResponseEntity<List<PaymentResponse>> getMyReceivedPayments(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {

        if (currentUserId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User ID could not be identified from token");
        }

        return ResponseEntity.ok(paymentService.getPaymentsBySeller(currentUserId));
    }

    /**
     * 4. Get all payments across the campus platform (ADMIN only)
     * GET /api/payments
     */
    @Operation(summary = "Get all campus payment transactions (Admin only)")
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only administrators can view all payment transactions");
        }

        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    /**
     * 5. Get payment by ID
     * GET /api/payments/{id}
     */
    @Operation(summary = "Get payment details by ID")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @Parameter(description = "Payment ID", example = "1")
            @PathVariable Long id) {

        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    /**
     * 6. Get payment by transaction reference code
     * GET /api/payments/reference/{reference}
     */
    @Operation(summary = "Get payment details by transaction reference")
    @GetMapping("/reference/{reference}")
    public ResponseEntity<PaymentResponse> getPaymentByReference(
            @Parameter(description = "Transaction reference (e.g. VEN-1234567890AB)", example = "VEN-1234567890AB")
            @PathVariable String reference) {

        return ResponseEntity.ok(
                paymentService.getPaymentByReference(reference));
    }

    /**
     * 7. Get payments by buyer (Admin or self only)
     * GET /api/payments/buyer/{buyerId}
     */
    @Operation(summary = "Get payments made by a specific buyer")
    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByBuyer(
            @Parameter(description = "Buyer User ID", example = "5")
            @PathVariable Long buyerId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        // Verify caller is either the buyer themself or a platform administrator
        if (currentUserId != null && !currentUserId.equals(buyerId) && !"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are only permitted to view your own payments");
        }

        return ResponseEntity.ok(paymentService.getPaymentsByBuyer(buyerId));
    }

    /**
     * 8. Get payments by seller (Admin or self only)
     * GET /api/payments/seller/{sellerId}
     */
    @Operation(summary = "Get payments received by a specific seller")
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsBySeller(
            @Parameter(description = "Seller User ID", example = "4")
            @PathVariable Long sellerId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role) {

        // Verify caller is either the seller themself or a platform administrator
        if (currentUserId != null && !currentUserId.equals(sellerId) && !"ADMIN".equalsIgnoreCase(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are only permitted to view your own received payments");
        }

        return ResponseEntity.ok(paymentService.getPaymentsBySeller(sellerId));
    }

    /**
     * 9. Update payment status (simulated gateway webhook / callback)
     * PATCH /api/payments/{id}/status
     */
    @Operation(summary = "Update payment status (simulated processing: PENDING -> SUCCESS/FAILED, SUCCESS -> REFUNDED)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @Parameter(description = "Payment ID", example = "1")
            @PathVariable Long id,
            @Parameter(description = "New payment status: SUCCESS, FAILED, REFUNDED")
            @RequestParam PaymentStatus status) {

        return ResponseEntity.ok(
                paymentService.updatePaymentStatus(id, status));
    }
}
