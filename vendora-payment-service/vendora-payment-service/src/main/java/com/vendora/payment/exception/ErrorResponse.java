package com.vendora.payment.exception;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * ERROR RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Standardized error structure returned to clients whenever an exception occurs.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getters and setters.
 * - @NoArgsConstructor / @AllArgsConstructor: Lombok constructors for Jackson serialization and testing.
 * - Consistent Error Contracts: Instead of returning raw Java stack traces to clients
 *   (which leak internal implementation details and look messy), the service catches
 *   exceptions and wraps them in this neat JSON object containing status, message, and path.
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    /**
     * Exact date and time when the error took place.
     */
    private LocalDateTime timestamp;

    /**
     * HTTP status code (e.g. 400, 401, 403, 404, 500).
     */
    private int status;

    /**
     * Short HTTP status reason phrase (e.g. "Bad Request", "Not Found").
     */
    private String error;

    /**
     * Detailed human-readable explanation of why the request failed.
     */
    private String message;

    /**
     * Request URI path that triggered the error (e.g. "/api/payments").
     */
    private String path;

    public ErrorResponse() {
    }

    public ErrorResponse(LocalDateTime timestamp, int status, String error, String message, String path) {
        this.timestamp = timestamp;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
