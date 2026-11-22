package com.vendora.gateway.service;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * =========================================================================================
 * GATEWAY JWT CRYPTOGRAPHIC SERVICE
 * =========================================================================================
 * 
 * Purpose:
 * Responsible for verifying the cryptographic signature and extracting user claims from
 * incoming JSON Web Tokens (JWT) at the API Gateway perimeter.
 * 
 * Cryptographic Mechanism:
 * - Uses HMAC-SHA256 (symmetric encryption with a shared 256-bit secret key).
 * - Decodes the Base64-encoded secret key into raw bytes and instantiates a javax.crypto.SecretKey.
 * - Parses incoming signed compact JWT tokens (JWS) using io.jsonwebtoken (JJWT) parser.
 * 
 * Annotations:
 * - @Service: Marks this class as a Spring business service bean available for dependency injection.
 */
@Service
public class JwtService {

    /**
     * Cryptographic secret key used to verify the HMAC-SHA256 signature of incoming JWT tokens.
     */
    private final SecretKey secretKey;

    /**
     * Constructor injection that decodes the Base64 secret key from application.properties (jwt.secret).
     * 
     * @param secret The Base64-encoded 256-bit secret key string.
     */
    public JwtService(@Value("${jwt.secret}") String secret) {
        // Decode the Base64 string into raw cryptographic key bytes
        byte[] keyBytes = Decoders.BASE64.decode(secret);

        // Construct the HMAC-SHA signing key
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Validates the JWT token signature and expiration date, returning all claims.
     * Throws JwtException or IllegalArgumentException if the token is forged, tampered with, or expired.
     * 
     * @param token The raw compact JWT string without the "Bearer " prefix.
     * @return Claims payload containing subject, email, role, and expiration timestamps.
     */
    public Claims validateToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)      // Verify using our shared secret key
                .build()
                .parseSignedClaims(token)   // Parses JWS and validates signature + expiration (exp claim)
                .getPayload();              // Extracts the decoded Claims body
    }

    /**
     * Extracts the user ID stored in the standard JWT "sub" (subject) claim.
     * 
     * @param claims Decoded JWT claims payload.
     * @return The user ID as a Long.
     */
    public Long extractUserId(Claims claims) {
        return Long.parseLong(claims.getSubject());
    }

    /**
     * Extracts the user email stored in the custom "email" claim.
     * 
     * @param claims Decoded JWT claims payload.
     * @return The user email string.
     */
    public String extractEmail(Claims claims) {
        return claims.get("email", String.class);
    }

    /**
     * Extracts the user role stored in the custom "role" claim (e.g., STUDENT, STAFF, ADMIN).
     * 
     * @param claims Decoded JWT claims payload.
     * @return The role string for downstream RBAC enforcement.
     */
    public String extractRole(Claims claims) {
        return claims.get("role", String.class);
    }
}
