package com.vendora.scrap.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * ============================================================================
 * JSON WEB TOKEN (JWT) UTILITY SERVICE
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Provides HMAC-SHA256 signature verification and claim extraction capabilities
 * for direct JWT inspection when required within the Scrap Service.
 *
 * CLAIMS EXTRACTED:
 * - Subject: String representation of the user's numeric database ID.
 * - email: User's registered academic email address.
 * - role: User's system role (STUDENT, COLLECTION_STAFF, ADMIN, etc.).
 * ============================================================================
 */
@Service
public class JwtService {

    // Cryptographic HMAC-SHA signing key initialized from Base64 configuration property
    private final SecretKey signingKey;

    /**
     * Initializes JwtService and decodes the Base64 secret key.
     *
     * @param secret Base64-encoded signing key (minimum 256 bits)
     */
    public JwtService(@Value("${jwt.secret:VmVuZG9yYUxvY2FsSnd0U2VjcmV0S2V5MzJCeXRlcyE=}") String secret) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Parses and cryptographically validates the token signature, returning the claims payload.
     *
     * @param token Compact JWT string
     * @return Decoded Claims body
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts the Subject claim representing the user's unique ID.
     */
    public String extractUserId(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Extracts the email claim from the token payload.
     */
    public String extractEmail(String token) {
        return extractAllClaims(token).get("email", String.class);
    }

    /**
     * Extracts the user role claim (e.g., "STUDENT", "COLLECTION_STAFF", "ADMIN").
     */
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    /**
     * Validates whether a token has a valid signature and has not expired.
     *
     * @param token Compact JWT string
     * @return true if token is valid and unexpired; false otherwise
     */
    public boolean isTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getExpiration() != null
                    && claims.getExpiration().after(new Date());
        } catch (Exception exception) {
            return false;
        }
    }
}
