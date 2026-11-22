package com.vendora.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.vendora.auth.dto.LoginRequest;
import com.vendora.auth.dto.LoginResponse;
import com.vendora.auth.dto.TokenValidationResponse;
import com.vendora.auth.service.AuthService;

/**
 * ============================================================================
 * AUTHENTICATION REST CONTROLLER
 * ============================================================================
 * Exposes authentication endpoints for campus user login and token validation.
 *
 * Concepts for Beginners:
 * - @RestController: Marks this class as an HTTP REST controller where returned objects
 *   are automatically converted into JSON HTTP responses.
 * - @RequestMapping("/api/auth"): Base path prefix for all endpoints in this controller.
 * - Stateless Token Exchange: User submits email/password and receives a JWT; subsequent
 *   requests pass the JWT in the `Authorization: Bearer <token>` header.
 * ============================================================================
 */
@Tag(name = "Authentication Controller", description = "Endpoints for user login and JWT token validation")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Constructor injection: Spring supplies the AuthService instance automatically.
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * User Login API
     * POST /api/auth/login
     *
     * Authenticates email and password against User Service via BCrypt and generates a signed JWT.
     *
     * @param request Validated login payload with email and password
     * @return 200 OK with LoginResponse containing JWT token
     */
    @Operation(summary = "Authenticate user credentials and receive JWT access token")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    /**
     * Token Validation API
     * GET /api/auth/validate
     *
     * Validates cryptographic authenticity, expiration, and claims of the passed JWT token.
     *
     * @param authHeader HTTP Authorization header containing "Bearer <token>"
     * @return 200 OK if token is valid; 401 UNAUTHORIZED if missing, expired, or invalid
     */
    @Operation(summary = "Validate JWT bearer token and inspect claims")
    @GetMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(
            @Parameter(description = "Bearer token in format 'Bearer <token>'", required = false)
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        TokenValidationResponse response = authService.validateToken(authHeader);

        // If validation failed, return 401 UNAUTHORIZED with diagnostic error message
        if (!response.isValid()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Return 200 OK with extracted user claims (userId, email, role)
        return ResponseEntity.ok(response);
    }
}
