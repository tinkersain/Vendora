package com.vendora.payment.service;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.payment.dto.PaymentRequest;
import com.vendora.payment.dto.PaymentResponse;
import com.vendora.payment.entity.Payment;
import com.vendora.payment.entity.PaymentMethod;
import com.vendora.payment.entity.PaymentStatus;
import com.vendora.payment.repository.PaymentRepository;

/**
 * ============================================================================
 * UNIT TESTS: PAYMENT SERVICE BUSINESS LOGIC
 * ============================================================================
 * Tests transaction creation, idempotency, role-based status transitions,
 * lookups, and branch coverage for fallback defaults.
 * ============================================================================
 */
class PaymentServiceTest {

    private PaymentRepository paymentRepository;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        paymentService = new PaymentService(paymentRepository);
    }

    @Test
    @DisplayName("createPayment - Success with full fields and idempotency key")
    void testCreatePaymentSuccess() {
        PaymentRequest req = new PaymentRequest();
        req.setBuyerId(1L);
        req.setSellerId(2L);
        req.setListingId(10L);
        req.setReferenceType("SCRAP");
        req.setReferenceId(50L);
        req.setAmount(new BigDecimal("500.00"));
        req.setPaymentMethod(PaymentMethod.UPI);
        req.setIdempotencyKey("KEY-12345");

        Payment saved = new Payment();
        saved.setId(100L);
        saved.setTransactionReference("VEN-TEST1234");
        saved.setIdempotencyKey("KEY-12345");
        saved.setReferenceType("SCRAP");
        saved.setReferenceId(50L);
        saved.setBuyerId(1L);
        saved.setSellerId(2L);
        saved.setAmount(new BigDecimal("500.00"));
        saved.setPaymentStatus(PaymentStatus.PENDING);

        when(paymentRepository.findByIdempotencyKey("KEY-12345")).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenReturn(saved);

        PaymentResponse resp = paymentService.createPayment(req);
        assertNotNull(resp);
        assertEquals(100L, resp.getId());
        assertEquals("VEN-TEST1234", resp.getTransactionReference());
        assertEquals("SCRAP", resp.getReferenceType());
        assertEquals(50L, resp.getReferenceId());
        assertEquals(PaymentStatus.PENDING, resp.getPaymentStatus());
    }

    @Test
    @DisplayName("createPayment - Fallback when idempotencyKey is null and reference fields are null")
    void testCreatePayment_NullKeyAndDefaults() {
        PaymentRequest req = new PaymentRequest();
        req.setBuyerId(1L);
        req.setSellerId(2L);
        req.setListingId(10L);
        req.setReferenceType(null); // Should default to "LISTING"
        req.setReferenceId(null);   // Should default to listingId (10L)
        req.setAmount(new BigDecimal("250.00"));
        req.setPaymentMethod(PaymentMethod.CARD);
        req.setIdempotencyKey(null);

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(101L);
            return p;
        });

        PaymentResponse resp = paymentService.createPayment(req);
        assertNotNull(resp);
        assertEquals(101L, resp.getId());
        assertEquals("LISTING", resp.getReferenceType());
        assertEquals(10L, resp.getReferenceId());
        assertNull(resp.getIdempotencyKey());
    }

    @Test
    @DisplayName("createPayment - Blank idempotencyKey is treated as null")
    void testCreatePayment_BlankIdempotencyKey() {
        PaymentRequest req = new PaymentRequest();
        req.setBuyerId(1L);
        req.setSellerId(2L);
        req.setAmount(new BigDecimal("100.00"));
        req.setPaymentMethod(PaymentMethod.CASH);
        req.setIdempotencyKey("   ");

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(102L);
            return p;
        });

        PaymentResponse resp = paymentService.createPayment(req);
        assertNotNull(resp);
        assertNull(resp.getIdempotencyKey());
    }

    @Test
    @DisplayName("createPayment - Idempotent check returns existing record")
    void testCreatePaymentIdempotentReturnsExisting() {
        PaymentRequest req = new PaymentRequest();
        req.setBuyerId(1L);
        req.setSellerId(2L);
        req.setAmount(new BigDecimal("500.00"));
        req.setPaymentMethod(PaymentMethod.UPI);
        req.setIdempotencyKey("KEY-EXISTING");

        Payment existing = new Payment();
        existing.setId(99L);
        existing.setTransactionReference("VEN-EXISTING");
        existing.setIdempotencyKey("KEY-EXISTING");
        existing.setPaymentStatus(PaymentStatus.SUCCESS);

        when(paymentRepository.findByIdempotencyKey("KEY-EXISTING")).thenReturn(Optional.of(existing));

        PaymentResponse resp = paymentService.createPayment(req);
        assertNotNull(resp);
        assertEquals(99L, resp.getId());
        assertEquals("VEN-EXISTING", resp.getTransactionReference());
    }

    @Test
    @DisplayName("createPayment - Throws BAD_REQUEST when buyerId equals sellerId")
    void testCreatePaymentSameBuyerAndSeller() {
        PaymentRequest req = new PaymentRequest();
        req.setBuyerId(1L);
        req.setSellerId(1L);
        req.setAmount(new BigDecimal("500.00"));
        req.setPaymentMethod(PaymentMethod.UPI);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> paymentService.createPayment(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("createPayment - Success when buyerId is null")
    void testCreatePayment_NullBuyerId() {
        PaymentRequest req = new PaymentRequest();
        req.setBuyerId(null);
        req.setSellerId(2L);
        req.setAmount(new BigDecimal("100.00"));
        req.setPaymentMethod(PaymentMethod.NET_BANKING);

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment p = invocation.getArgument(0);
            p.setId(103L);
            return p;
        });

        PaymentResponse resp = paymentService.createPayment(req);
        assertNotNull(resp);
        assertEquals(103L, resp.getId());
    }

    @Test
    @DisplayName("updatePaymentStatus - PENDING to SUCCESS")
    void testUpdatePaymentStatusSuccess() {
        Payment p = new Payment();
        p.setId(1L);
        p.setPaymentStatus(PaymentStatus.PENDING);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(p));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        PaymentResponse resp = paymentService.updatePaymentStatus(1L, PaymentStatus.SUCCESS);
        assertEquals(PaymentStatus.SUCCESS, resp.getPaymentStatus());
    }

    @Test
    @DisplayName("updatePaymentStatus - PENDING to FAILED")
    void testUpdatePaymentStatus_PendingToFailed() {
        Payment p = new Payment();
        p.setId(1L);
        p.setPaymentStatus(PaymentStatus.PENDING);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(p));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        PaymentResponse resp = paymentService.updatePaymentStatus(1L, PaymentStatus.FAILED);
        assertEquals(PaymentStatus.FAILED, resp.getPaymentStatus());
    }

    @Test
    @DisplayName("updatePaymentStatus - SUCCESS to REFUNDED")
    void testUpdatePaymentStatus_SuccessToRefunded() {
        Payment p = new Payment();
        p.setId(1L);
        p.setPaymentStatus(PaymentStatus.SUCCESS);

        when(paymentRepository.findById(1L)).thenReturn(Optional.of(p));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        PaymentResponse resp = paymentService.updatePaymentStatus(1L, PaymentStatus.REFUNDED);
        assertEquals(PaymentStatus.REFUNDED, resp.getPaymentStatus());
    }

    @Test
    @DisplayName("updatePaymentStatus - Invalid transitions throw BAD_REQUEST")
    void testUpdatePaymentStatusInvalidTransitions() {
        // FAILED cannot transition to SUCCESS
        Payment pFailed = new Payment();
        pFailed.setId(1L);
        pFailed.setPaymentStatus(PaymentStatus.FAILED);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(pFailed));

        ResponseStatusException ex1 = assertThrows(ResponseStatusException.class,
                () -> paymentService.updatePaymentStatus(1L, PaymentStatus.SUCCESS));
        assertEquals(HttpStatus.BAD_REQUEST, ex1.getStatusCode());

        // REFUNDED cannot transition to SUCCESS
        Payment pRefunded = new Payment();
        pRefunded.setId(2L);
        pRefunded.setPaymentStatus(PaymentStatus.REFUNDED);
        when(paymentRepository.findById(2L)).thenReturn(Optional.of(pRefunded));

        ResponseStatusException ex2 = assertThrows(ResponseStatusException.class,
                () -> paymentService.updatePaymentStatus(2L, PaymentStatus.SUCCESS));
        assertEquals(HttpStatus.BAD_REQUEST, ex2.getStatusCode());

        // PENDING cannot transition directly to REFUNDED
        Payment pPending = new Payment();
        pPending.setId(3L);
        pPending.setPaymentStatus(PaymentStatus.PENDING);
        when(paymentRepository.findById(3L)).thenReturn(Optional.of(pPending));

        ResponseStatusException ex3 = assertThrows(ResponseStatusException.class,
                () -> paymentService.updatePaymentStatus(3L, PaymentStatus.REFUNDED));
        assertEquals(HttpStatus.BAD_REQUEST, ex3.getStatusCode());
    }

    @Test
    @DisplayName("getAllPayments - Returns list")
    void testGetAllPayments() {
        Payment p = new Payment();
        p.setId(1L);
        when(paymentRepository.findAll()).thenReturn(java.util.List.of(p));

        java.util.List<PaymentResponse> list = paymentService.getAllPayments();
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("getPaymentById - Success")
    void testGetPaymentById_Success() {
        Payment p = new Payment();
        p.setId(1L);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(p));

        PaymentResponse resp = paymentService.getPaymentById(1L);
        assertNotNull(resp);
        assertEquals(1L, resp.getId());
    }

    @Test
    @DisplayName("getPaymentById - NotFound throws 404")
    void testGetPaymentById_NotFound() {
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> paymentService.getPaymentById(999L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("getPaymentByReference - Success")
    void testGetPaymentByReference_Success() {
        Payment p = new Payment();
        p.setId(1L);
        p.setTransactionReference("REF-123");
        when(paymentRepository.findByTransactionReference("REF-123")).thenReturn(Optional.of(p));

        PaymentResponse resp = paymentService.getPaymentByReference("REF-123");
        assertNotNull(resp);
        assertEquals("REF-123", resp.getTransactionReference());
    }

    @Test
    @DisplayName("getPaymentByReference - NotFound throws 404")
    void testGetPaymentByReference_NotFound() {
        when(paymentRepository.findByTransactionReference("REF-UNKNOWN")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> paymentService.getPaymentByReference("REF-UNKNOWN"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("getPaymentsByBuyer - Success")
    void testGetPaymentsByBuyer() {
        Payment p = new Payment();
        p.setBuyerId(10L);
        when(paymentRepository.findByBuyerId(10L)).thenReturn(java.util.List.of(p));

        java.util.List<PaymentResponse> list = paymentService.getPaymentsByBuyer(10L);
        assertEquals(1, list.size());
    }

    @Test
    @DisplayName("getPaymentsBySeller - Success")
    void testGetPaymentsBySeller() {
        Payment p = new Payment();
        p.setSellerId(20L);
        when(paymentRepository.findBySellerId(20L)).thenReturn(java.util.List.of(p));

        java.util.List<PaymentResponse> list = paymentService.getPaymentsBySeller(20L);
        assertEquals(1, list.size());
    }
}
