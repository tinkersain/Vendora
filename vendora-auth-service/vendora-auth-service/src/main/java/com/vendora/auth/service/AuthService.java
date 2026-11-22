package com.vendora.auth.service;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.auth.client.UserClient;
import com.vendora.auth.dto.AuthUserDetails;
import com.vendora.auth.dto.LoginRequest;
import com.vendora.auth.dto.LoginResponse;
import com.vendora.auth.dto.TokenValidationResponse;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

/**
 * ============================================================================
 * AUTHENTICATION BUSINESS SERVICE
 * ============================================================================
 * Coordinates authentication logic:
 * 1. Sanitizes user email and delegates user fetching to Resilient UserClient
 *    protected by Resilience4j Circuit Breaker.
 * 2. Matches submitted plaintext password against stored BCrypt hash.
 * 3. Asserts account status is ACTIVE (not suspended or pending).
 * 4. Signs a JWT access token containing subject (userId), email, and role claims.
 * 5. Provides standalone token validation for gateway / microservice security checks.
 *
 * Concepts for Beginners:
 * - BCrypt Password Hashing: A slow, salted, one-way cryptographic hash algorithm
 *   designed to be immune to rainbow table and brute-force attacks.
 * - Resilience and Fault Tolerance: Circuit Breaker pattern isolates User Service
 *   outages, preventing cascading thread exhaustion and providing fail-fast responses.
 * ============================================================================
 */
@Service
public class AuthService {

    /**
     * Resilient User Client protected with Resilience4j Circuit Breaker.
     */
    private final UserClient userClient;

    /**
     * JWT helper service for token generation and claims parsing.
     */
    private final JwtService jwtService;

    /**
     * BCrypt password encoder for secure hash verification.
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * Secret key shared among internal microservices to protect internal Feign endpoints.
     */
    @Value("${internal.service.secret:VendoraLocalInternalSecret2026}")
    private String internalServiceSecret = "VendoraLocalInternalSecret2026";

    /**
     * Constructor injection of required collaborator beans.
     *
     * @param userClient Resilient UserClient wrapper with Circuit Breaker
     * @param jwtService JWT generator and validator
     * @param passwordEncoder BCrypt password encoder
     */
    public AuthService(
            UserClient userClient,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.userClient = userClient;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticates user credentials and generates a signed JWT.
     *
     * @param request LoginRequest containing email and password
     * @return LoginResponse with access token and user metadata
     */
    public LoginResponse login(LoginRequest request) {

        // Normalize email to lowercase and trim surrounding spaces
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Step 1: Fetch user credentials via Resilient User Client (Circuit Breaker protected)
        AuthUserDetails user = userClient.getUserByEmail(email, internalServiceSecret);

        // Step 2: Verify user existence and verify password using BCrypt password encoder
        // Note: Using uniform 401 error message conceals whether user exists vs password wrong to prevent email enumeration
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        // Step 3: Check account status (must be ACTIVE to log in)
        if (!"ACTIVE".equalsIgnoreCase(user.getAccountStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Your account is not active");
        }

        // Step 4: Generate cryptographically signed JWT access token
        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        // Step 5: Construct and return login response
        return new LoginResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getRole(),
                jwtService.getExpirationInMillis()
        );
    }

    /**
     * Validates an authorization header / JWT token string, verifies cryptographic signature,
     * checks expiration, and extracts user claims.
     *
     * @param authHeader Bearer authorization header or raw JWT token string
     * @return TokenValidationResponse containing validity boolean and claims
     */
    public TokenValidationResponse validateToken(String authHeader) {

        // Validate header presence and Bearer scheme format
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return TokenValidationResponse.invalid("Missing or invalid Authorization header");
        }

        // Extract raw compact JWT string
        String token = authHeader.substring(7).trim();

        try {
            // Extract claims; will throw JwtException if expired, malformed, or signature invalid
            Claims claims = jwtService.extractAllClaims(token);
            Long userId = Long.parseLong(claims.getSubject());
            String email = claims.get("email", String.class);
            String role = claims.get("role", String.class);

            // Construct and return valid validation response
            return TokenValidationResponse.valid(userId, email, role);

        } catch (JwtException | IllegalArgumentException ex) {
            // Signature verification failed, token expired, or malformed claims
            return TokenValidationResponse.invalid("Invalid or expired token: " + ex.getMessage());
        }
    }
}
