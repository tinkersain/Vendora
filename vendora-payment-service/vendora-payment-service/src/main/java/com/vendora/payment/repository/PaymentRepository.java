package com.vendora.payment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.payment.entity.Payment;

/**
 * ============================================================================
 * PAYMENT REPOSITORY INTERFACE
 * ============================================================================
 * Spring Data JPA repository for the `payments` table.
 * Generates SQL queries automatically at runtime based on method naming conventions.
 *
 * Concepts for Beginners:
 * - JpaRepository<Payment, Long>: Provides out-of-the-box CRUD methods (save,
 *   findById, findAll, deleteById, count) without writing raw SQL.
 * - Derived Query Methods: Methods like `findByBuyerId` are translated into
 *   "SELECT * FROM payments WHERE buyer_id = ?" automatically by Spring Data JPA.
 * - Optional<Payment>: Wraps the return value to prevent NullPointerExceptions when a
 *   record may not exist in the database.
 * ============================================================================
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Looks up a payment record by its unique transaction reference string.
     * Example SQL: SELECT * FROM payments WHERE transaction_reference = ?
     *
     * @param transactionReference Human-readable reference code (e.g. VEN-8A19DF7B012C)
     * @return Optional containing the Payment entity if found, or Optional.empty()
     */
    Optional<Payment> findByTransactionReference(String transactionReference);

    /**
     * Looks up an existing payment using client-supplied idempotency key.
     * Used to prevent duplicate processing on retried payment requests.
     * Example SQL: SELECT * FROM payments WHERE idempotency_key = ?
     *
     * @param idempotencyKey Client's unique transaction idempotency key
     * @return Optional containing the Payment entity if found
     */
    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    /**
     * Finds all payments initiated by a specific campus buyer.
     * Example SQL: SELECT * FROM payments WHERE buyer_id = ?
     *
     * @param buyerId User ID of the buyer
     * @return List of matching Payment records
     */
    List<Payment> findByBuyerId(Long buyerId);

    /**
     * Finds all payments received by a specific campus seller.
     * Example SQL: SELECT * FROM payments WHERE seller_id = ?
     *
     * @param sellerId User ID of the seller
     * @return List of matching Payment records
     */
    List<Payment> findBySellerId(Long sellerId);
}
