package com.vendora.helpdesk.exception;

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
 * Unit tests for GlobalExceptionHandler and ErrorResponse.
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/helpdesk/tickets/test");
    }

    @Test
    @DisplayName("handleResponseStatus - returns correct error response with reason")
    void testHandleResponseStatus() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleResponseStatus(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Ticket not found", response.getBody().getMessage());
        assertEquals("/api/helpdesk/tickets/test", response.getBody().getPath());
    }

    @Test
    @DisplayName("handleResponseStatus - handles null reason fallback and non-standard HTTP status")
    void testHandleResponseStatus_NullReasonAndUnknownStatus() {
        // Null reason branch: ex.getReason() == null
        ResponseStatusException exNullReason = new ResponseStatusException(HttpStatus.BAD_REQUEST);
        ResponseEntity<ErrorResponse> response1 = exceptionHandler.handleResponseStatus(exNullReason, request);
        assertNotNull(response1.getBody());
        assertEquals(400, response1.getBody().getStatus());

        // Unknown status code branch: status == null -> "Error"
        ResponseStatusException exUnknownStatus = mock(ResponseStatusException.class);
        when(exUnknownStatus.getStatusCode()).thenReturn(HttpStatusCode.valueOf(999));
        when(exUnknownStatus.getReason()).thenReturn("Custom error");
        ResponseEntity<ErrorResponse> response2 = exceptionHandler.handleResponseStatus(exUnknownStatus, request);
        assertNotNull(response2.getBody());
        assertEquals("Error", response2.getBody().getError());
        assertEquals("Custom error", response2.getBody().getMessage());
    }

    @Test
    @DisplayName("handleValidationErrors - returns 400 Bad Request")
    void testHandleValidationErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("ticketCreateRequest", "title", "Title is required");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationErrors(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("title: Title is required", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleIllegalArgument - returns 400 Bad Request")
    void testHandleIllegalArgument() {
        IllegalArgumentException ex = new IllegalArgumentException("Invalid ticket category");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalArgument(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid ticket category", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleGeneralException - returns 500 Internal Server Error with message")
    void testHandleGeneralException() {
        Exception ex = new RuntimeException("Unexpected facility error");
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGeneralException(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Unexpected facility error", response.getBody().getMessage());
    }

    @Test
    @DisplayName("handleGeneralException - returns 500 Internal Server Error when message is null")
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

        ErrorResponse defaultConstructorRes = new ErrorResponse();
        assertNotNull(defaultConstructorRes);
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
