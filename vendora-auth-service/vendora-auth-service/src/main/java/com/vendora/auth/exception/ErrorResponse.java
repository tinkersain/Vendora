package com.vendora.auth.exception;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * ERROR RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Standardized JSON error response returned when an exception occurs in the Auth Service.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating boilerplate getter and setter code.
 * - Explicit Accessors: Guarantees full compatibility across all IDEs (Eclipse, STS).
 * ============================================================================
 */
@Getter
@Setter
public class ErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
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
