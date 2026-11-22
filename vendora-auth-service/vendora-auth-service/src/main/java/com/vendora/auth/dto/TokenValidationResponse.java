package com.vendora.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * ============================================================================
 * TOKEN VALIDATION RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Carries the result of verifying a JWT token's signature, expiration, and claims.
 * Used by the API Gateway or frontend clients calling `/api/auth/validate`.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations generating getters and setters automatically.
 * - Explicit Accessors & Constructors: Written explicitly so that any IDE (Eclipse,
 *   STS, IntelliJ, VS Code) works out-of-the-box even if the Lombok IDE agent is not installed.
 * - Factory Methods (`valid()`, `invalid()`): Static factory methods that simplify
 *   creating cleanly formatted response objects without messy constructor invocations.
 * ============================================================================
 */
@Getter
@Setter
public class TokenValidationResponse {

    /**
     * Whether the token is cryptographically authentic and not expired.
     */
    @Schema(description = "Token validity status", example = "true")
    private boolean valid;

    /**
     * User ID extracted from the token's subject claim (null if invalid).
     */
    @Schema(description = "User ID", example = "1")
    private Long userId;

    /**
     * User email extracted from the token claims (null if invalid).
     */
    @Schema(description = "User email", example = "student@vendora.com")
    private String email;

    /**
     * User role extracted from the token claims (null if invalid).
     */
    @Schema(description = "User role", example = "STUDENT")
    private String role;

    /**
     * Descriptive message explaining validation outcome or error reason.
     */
    @Schema(description = "Validation message", example = "Token is valid")
    private String message;

    /**
     * Default zero-argument constructor for Jackson JSON deserialization.
     */
    public TokenValidationResponse() {
    }

    /**
     * Parameterized constructor initializing all validation fields.
     */
    public TokenValidationResponse(boolean valid, Long userId, String email, String role, String message) {
        this.valid = valid;
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.message = message;
    }

    /**
     * Convenience factory method for constructing a valid token response.
     */
    public static TokenValidationResponse valid(Long userId, String email, String role) {
        return new TokenValidationResponse(true, userId, email, role, "Token is valid");
    }

    /**
     * Convenience factory method for constructing an invalid token response.
     */
    public static TokenValidationResponse invalid(String message) {
        return new TokenValidationResponse(false, null, null, null, message);
    }

    // ========================================================================
    // EXPLICIT GETTERS AND SETTERS
    // (Ensures zero compilation errors in Eclipse/STS even without Lombok agent)
    // ========================================================================

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
