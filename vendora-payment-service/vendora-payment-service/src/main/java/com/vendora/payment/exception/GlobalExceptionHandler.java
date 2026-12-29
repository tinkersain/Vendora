package com.vendora.payment.exception;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

/**
 * ============================================================================
 * GLOBAL EXCEPTION HANDLER
 * ============================================================================
 * Intercepts all unhandled exceptions thrown across controllers and transforms them
 * into clean, predictable JSON ErrorResponse bodies.
 *
 * Concepts for Beginners:
 * - @RestControllerAdvice: An AOP (Aspect-Oriented Programming) advice that wraps around
 *   all @RestController classes across the application to handle errors centrally.
 * - @ExceptionHandler: Specifies which Java exception type the method catches.
 * - Clean Separation: Eliminates duplicate try-catch boilerplate in individual controller methods.
 * ============================================================================
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Spring Web's ResponseStatusException (e.g., 400 Bad Request, 404 Not Found, 403 Forbidden).
     *
     * @param ex The thrown ResponseStatusException
     * @param request The current HTTP servlet request
     * @return Formatted ErrorResponse ResponseEntity
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(
            ResponseStatusException ex, HttpServletRequest request) {

        // Resolve HTTP status enum from code to extract reason phrase
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        String errorName = status != null ? status.getReasonPhrase() : "Error";

        // Build standardized response
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                ex.getStatusCode().value(),
                errorName,
                ex.getReason() != null ? ex.getReason() : ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(ex.getStatusCode()).body(response);
    }

    /**
     * Handles validation errors when @Valid annotations fail on request DTOs.
     * Combines multiple field validation errors into a single readable string.
     *
     * @param ex MethodArgumentNotValidException containing binding errors
     * @param request Current HTTP servlet request
     * @return Formatted ErrorResponse with 400 BAD_REQUEST
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        // Collect all field validation errors into a comma-separated list
        String combinedErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(field -> field.getField() + ": " + field.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                combinedErrors,
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Handles IllegalArgumentException thrown when invalid business arguments are supplied.
     *
     * @param ex IllegalArgumentException
     * @param request Current HTTP servlet request
     * @return Formatted ErrorResponse with 400 BAD_REQUEST
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(response);
    }

    // Broken JSON, a wrong value type or a missing parameter is the caller's mistake, so return 400.
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class})
    public ResponseEntity<ErrorResponse> handleUnreadableRequest(
            Exception ex, HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                "The request has a missing or invalid value",
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Fallback catch-all handler for any unexpected system exceptions (e.g. database timeout).
     * Prevents 500 stack traces from being leaked to users.
     *
     * @param ex Unchecked Exception
     * @param request Current HTTP servlet request
     * @return Formatted ErrorResponse with 500 INTERNAL_SERVER_ERROR
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(
            Exception ex, HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                ex.getMessage() != null ? ex.getMessage() : "An unexpected server error occurred",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
