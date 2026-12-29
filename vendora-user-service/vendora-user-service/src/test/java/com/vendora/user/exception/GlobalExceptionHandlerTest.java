package com.vendora.user.exception;

import java.time.LocalDateTime;
import java.util.Collections;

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
 * Tests error handling, null reason/message fallbacks, custom status resolution,
 * and ErrorResponse formatting for the User Service.
 * ============================================================================
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/users/profile");
    }

    @Test
    @DisplayName("handleResponseStatus - should return mapped error response with reason")
    void handleResponseStatus_WithReason() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");

        ResponseEntity<ErrorResponse> response = handler.handleResponseStatus(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("User not found", response.getBody().getMessage());
        assertEquals("/api/users/profile", response.getBody().getPath());
    }

    @Test
    @DisplayName("handleResponseStatus - fallback when reason is null")
    void handleResponseStatus_NullReason() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.BAD_REQUEST);

        ResponseEntity<ErrorResponse> response = handler.handleResponseStatus(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleResponseStatus - fallback when status code is unresolved/custom")
    void handleResponseStatus_UnresolvedStatus() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatusCode.valueOf(499), "Custom Error");

        ResponseEntity<ErrorResponse> response = handler.handleResponseStatus(ex, request);

        assertEquals(499, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Error", response.getBody().getError());
    }

    @Test
    @DisplayName("handleValidationErrors - should return bad request with combined field errors")
    void handleValidationErrors_Test() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("userRegistrationRequest", "email", "Invalid email format");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        ResponseEntity<ErrorResponse> response = handler.handleValidationErrors(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("email: Invalid email format", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleIllegalArgument - should return bad request")
    void handleIllegalArgument_Test() {
        IllegalArgumentException ex = new IllegalArgumentException("Illegal argument supplied");

        ResponseEntity<ErrorResponse> response = handler.handleIllegalArgument(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Illegal argument supplied", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleGeneralException - should return internal server error with message")
    void handleGeneralException_Test() {
        Exception ex = new RuntimeException("Database timeout");

        ResponseEntity<ErrorResponse> response = handler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Database timeout", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleGeneralException - fallback message when message is null")
    void handleGeneralException_NullMessage() {
        Exception ex = new RuntimeException((String) null);

        ResponseEntity<ErrorResponse> response = handler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("An unexpected server error occurred", response.getBody().getMessage());
    }

    @Test
    @DisplayName("ErrorResponse - getters, setters and constructors")
    void testErrorResponseDto() {
        LocalDateTime now = LocalDateTime.now();
        ErrorResponse err = new ErrorResponse(now, 400, "Bad Request", "Detail message", "/test");

        assertEquals(now, err.getTimestamp());
        assertEquals(400, err.getStatus());
        assertEquals("Bad Request", err.getError());
        assertEquals("Detail message", err.getMessage());
        assertEquals("/test", err.getPath());

        ErrorResponse empty = new ErrorResponse();
        empty.setTimestamp(now);
        empty.setStatus(500);
        empty.setError("Server Error");
        empty.setMessage("Oops");
        empty.setPath("/path");

        assertEquals(500, empty.getStatus());
        assertEquals("Server Error", empty.getError());
    }

    @Test
    @DisplayName("handleUnreadableRequest - should return 400 without leaking parser details")
    void handleUnreadableRequest_Returns400() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUnreadableRequest(new RuntimeException("parser details"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("The request has a missing or invalid value", response.getBody().getMessage());
    }
}
