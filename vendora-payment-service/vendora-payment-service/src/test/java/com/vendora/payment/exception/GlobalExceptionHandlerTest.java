package com.vendora.payment.exception;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * ============================================================================
 * UNIT TESTS: GLOBAL EXCEPTION HANDLER
 * ============================================================================
 * Tests error handling, status resolution, null reason/message fallbacks, and
 * standardized ErrorResponse DTO fields.
 * ============================================================================
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/payments/test");
    }

    @Test
    @DisplayName("handleResponseStatus - returns correct error response with reason")
    void testHandleResponseStatus_WithReason() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResponseStatus(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Payment not found", response.getBody().getMessage());
        assertEquals("/api/payments/test", response.getBody().getPath());
    }

    @Test
    @DisplayName("handleResponseStatus - fallback when reason is null")
    void testHandleResponseStatus_NullReason() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.BAD_REQUEST);
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResponseStatus(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleResponseStatus - fallback when status is custom/unresolved")
    void testHandleResponseStatus_UnresolvedStatus() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatusCode.valueOf(499), "Custom Error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResponseStatus(ex, request);

        assertEquals(499, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Error", response.getBody().getError());
    }

    @Test
    @DisplayName("handleValidationErrors - returns 400 Bad Request with field errors")
    void testHandleValidationErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("paymentRequest", "amount", "Amount is required");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationErrors(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("amount: Amount is required", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleIllegalArgument - returns 400 Bad Request")
    void testHandleIllegalArgument() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid payment method");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalArgument(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid payment method", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleGeneralException - returns 500 with custom message")
    void testHandleGeneralException() {
        Exception ex = new RuntimeException("Gateway connection failed");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Gateway connection failed", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleGeneralException - returns 500 with fallback message when message is null")
    void testHandleGeneralException_NullMessage() {
        Exception ex = new RuntimeException((String) null);
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("An unexpected server error occurred", response.getBody().getMessage());
    }

    @Test
    @DisplayName("ErrorResponse getters and setters")
    void testErrorResponse() {
        ErrorResponse res = new ErrorResponse(LocalDateTime.now(), 400, "Bad Request", "Error message", "/path");
        res.setStatus(404);
        res.setError("Not Found");
        res.setMessage("Item not found");
        res.setPath("/new-path");
        res.setTimestamp(LocalDateTime.now());

        assertEquals(404, res.getStatus());
        assertEquals("Not Found", res.getError());
        assertEquals("Item not found", res.getMessage());
        assertEquals("/new-path", res.getPath());
        assertNotNull(res.getTimestamp());
    }

    @Test
    @DisplayName("handleUnreadableRequest - should return 400 without leaking parser details")
    void handleUnreadableRequest_Returns400() {
        ResponseEntity<ErrorResponse> response =
                exceptionHandler.handleUnreadableRequest(new RuntimeException("parser details"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("The request has a missing or invalid value", response.getBody().getMessage());
    }
}
