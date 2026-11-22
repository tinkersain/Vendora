package com.vendora.payment.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.payment.dto.PaymentRequest;
import com.vendora.payment.dto.PaymentResponse;
import com.vendora.payment.entity.Payment;
import com.vendora.payment.entity.PaymentStatus;
import com.vendora.payment.repository.PaymentRepository;

/**
 * ============================================================================
 * PAYMENT BUSINESS LOGIC SERVICE
 * ============================================================================
 * Coordinates financial transaction processing, idempotency validation,
 * state transition integrity checks, and entity-to-DTO data mapping.
 *
 * Concepts for Beginners:
 * - @Service: Marks this class as a Spring business service component eligible for dependency injection.
 * - @Transactional: Ensures all database operations within a method execute inside a single transaction;
 *   if any exception occurs, changes are automatically rolled back.
 * - Idempotency Pattern: If network timeouts cause a user or client to re-post a payment,
 *   we return the pre-existing record rather than deducting money twice.
 * - State Machine: Enforces valid status transitions (PENDING -> SUCCESS/FAILED, SUCCESS -> REFUNDED).
 * ============================================================================
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    /**
     * Constructor injection: Spring injects the PaymentRepository instance automatically.
     */
    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /**
     * 1. Create a new payment transaction with Idempotency protection.
     *
     * @param dto Incoming payment request payload
     * @return PaymentResponse containing transaction reference and status
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest dto) {

        // Step A: Check if an idempotency key was supplied by the client
        if (dto.getIdempotencyKey() != null && !dto.getIdempotencyKey().isBlank()) {
            Optional<Payment> existing = paymentRepository.findByIdempotencyKey(dto.getIdempotencyKey().trim());
            // If already processed, return the existing transaction record safely
            if (existing.isPresent()) {
                return mapToResponse(existing.get());
            }
        }

        // Step B: Business Rule - Buyer and seller cannot be the exact same user
        if (dto.getBuyerId() != null && dto.getBuyerId().equals(dto.getSellerId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Buyer and seller cannot be the same user");
        }

        // Step C: Initialize new Payment entity and generate unique business reference
        Payment payment = new Payment();

        // Generate human-friendly reference e.g., "VEN-A1B2C3D4E5F6"
        payment.setTransactionReference(
                "VEN-" + UUID.randomUUID().toString()
                        .substring(0, 12).toUpperCase());

        // Assign sanitized idempotency key (or null if absent)
        payment.setIdempotencyKey(dto.getIdempotencyKey() != null && !dto.getIdempotencyKey().isBlank()
                ? dto.getIdempotencyKey().trim() : null);

        // Assign reference type with default fallback to LISTING
        payment.setReferenceType(dto.getReferenceType() != null ? dto.getReferenceType() : "LISTING");

        // Assign reference ID (fallback to listingId if referenceId is omitted)
        payment.setReferenceId(dto.getReferenceId() != null ? dto.getReferenceId() : dto.getListingId());

        // Set financial and participant attributes
        payment.setBuyerId(dto.getBuyerId());
        payment.setSellerId(dto.getSellerId());
        payment.setListingId(dto.getListingId());
        payment.setAmount(dto.getAmount());
        payment.setCurrency("INR");
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setDescription(dto.getDescription());
        payment.setPaymentStatus(PaymentStatus.PENDING); // Initial state is PENDING

        // Step D: Save entity to MySQL via JPA repository
        Payment savedPayment = paymentRepository.save(payment);

        // Step E: Convert entity to response DTO and return
        return mapToResponse(savedPayment);
    }

    /**
     * 2. Retrieve all payments across the campus platform (Admin use).
     *
     * @return List of all payment response records
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 3. Retrieve payment by its primary database ID.
     *
     * @param id Database primary key ID
     * @return PaymentResponse DTO
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        Payment payment = findPaymentOrThrow(id);
        return mapToResponse(payment);
    }

    /**
     * 4. Retrieve payment using human-readable transaction reference.
     *
     * @param reference Transaction reference string (e.g. VEN-1234567890AB)
     * @return PaymentResponse DTO
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByReference(String reference) {
        Payment payment = paymentRepository
                .findByTransactionReference(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found with reference: " + reference));

        return mapToResponse(payment);
    }

    /**
     * 5. Retrieve all payments initiated by a specific buyer.
     *
     * @param buyerId User ID of the buyer
     * @return List of payment records made by buyer
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByBuyer(Long buyerId) {
        return paymentRepository.findByBuyerId(buyerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 6. Retrieve all payments received by a specific seller.
     *
     * @param sellerId User ID of the seller
     * @return List of payment records received by seller
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsBySeller(Long sellerId) {
        return paymentRepository.findBySellerId(sellerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * 7. Simulate payment processing status transition (Callback / Webhook handler).
     * Enforces valid state machine rules:
     * - PENDING -> SUCCESS or FAILED
     * - SUCCESS -> REFUNDED
     *
     * @param id Payment primary key ID
     * @param newStatus Target status to transition to
     * @return Updated payment response record
     */
    @Transactional
    public PaymentResponse updatePaymentStatus(Long id, PaymentStatus newStatus) {
        Payment payment = findPaymentOrThrow(id);
        PaymentStatus currentStatus = payment.getPaymentStatus();

        // Enforce state transition rules
        boolean validTransition =
                (currentStatus == PaymentStatus.PENDING
                        && (newStatus == PaymentStatus.SUCCESS
                        || newStatus == PaymentStatus.FAILED))
                || (currentStatus == PaymentStatus.SUCCESS
                        && newStatus == PaymentStatus.REFUNDED);

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment status transition from "
                            + currentStatus + " to " + newStatus);
        }

        // Apply new status and persist
        payment.setPaymentStatus(newStatus);
        return mapToResponse(paymentRepository.save(payment));
    }

    /**
     * Helper Method: Finds payment by ID or throws 404 NOT_FOUND exception.
     */
    private Payment findPaymentOrThrow(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found with ID: " + id));
    }

    /**
     * Mapper Helper: Converts Payment JPA entity into a client-safe PaymentResponse DTO.
     *
     * @param payment The entity retrieved from MySQL
     * @return PaymentResponse DTO
     */
    public PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse dto = new PaymentResponse();

        dto.setId(payment.getId());
        dto.setTransactionReference(payment.getTransactionReference());
        dto.setIdempotencyKey(payment.getIdempotencyKey());
        dto.setReferenceType(payment.getReferenceType());
        dto.setReferenceId(payment.getReferenceId());
        dto.setBuyerId(payment.getBuyerId());
        dto.setSellerId(payment.getSellerId());
        dto.setListingId(payment.getListingId());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setPaymentStatus(payment.getPaymentStatus());
        dto.setDescription(payment.getDescription());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());

        return dto;
    }
}
