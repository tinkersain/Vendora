package com.vendora.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ============================================================================
 * LOGIN RESPONSE DATA TRANSFER OBJECT (DTO)
 * ============================================================================
 * Returned upon successful authentication, containing the generated JWT bearer token,
 * token type, user identification, user role, and expiration duration in milliseconds.
 *
 * Concepts for Beginners:
 * - @Getter / @Setter: Lombok annotations eliminating manual getter and setter boilerplate.
 * - Explicit Accessors: Guarantees full compatibility across all IDEs (Eclipse, STS).
 * ============================================================================
 */
@Getter
@Setter
@NoArgsConstructor
public class LoginResponse {

    @Schema(description = "Cryptographically signed JWT token")
    private String accessToken;

    @Schema(description = "Authorization scheme type", example = "Bearer")
    private String tokenType;

    @Schema(description = "User ID", example = "1")
    private Long userId;

    @Schema(description = "User email", example = "student@vendora.com")
    private String email;

    @Schema(description = "System role", example = "STUDENT")
    private String role;

    @Schema(description = "Token expiration duration in milliseconds", example = "86400000")
    private long expiresIn;

    public LoginResponse() {
        this.tokenType = "Bearer";
    }

    public LoginResponse(String accessToken, Long userId,
                         String email, String role, long expiresIn) {
        this.accessToken = accessToken;
        this.tokenType = "Bearer";
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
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

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }
}
