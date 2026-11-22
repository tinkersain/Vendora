package com.vendora.auth.service;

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
 * JSON WEB TOKEN (JWT) CRYPTOGRAPHIC SERVICE
 * ============================================================================
 * Handles cryptographic generation, signature signing, and claim parsing for JWTs.
 * Uses HMAC-SHA256 (HS256) symmetric cryptography with a shared secret key.
 *
 * Concepts for Beginners:
 * - JWT Anatomy: A JWT consists of three Base64URL parts separated by dots:
 *   1. Header (Algorithm & Token Type)
 *   2. Payload (Claims: subject, email, role, issuedAt, expiration)
 *   3. Signature (HMAC-SHA256 signature calculated over header + payload using the secret key)
 * - Tamper-Proof: Any modification to claims invalidates the cryptographic signature,
 *   preventing malicious users from forging user IDs or roles.
 * ============================================================================
 */
@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long jwtExpiration;

    /**
     * Initializes the JWT Service by decoding the Base64 signing secret from configuration.
     *
     * @param secret Base64-encoded secret key string from `jwt.secret`
     * @param jwtExpiration Token validity duration in milliseconds from `jwt.expiration`
     */
    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long jwtExpiration) {

        // Decode the Base64 secret into raw bytes and create a cryptographic SecretKey for HMAC-SHA
        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.jwtExpiration = jwtExpiration;
    }

    /**
     * Generates a compact, URL-safe JWT string containing user identity and role.
     *
     * @param userId Primary user ID (stored in 'sub' claim)
     * @param email User email (stored in custom 'email' claim)
     * @param role User system role (stored in custom 'role' claim)
     * @return Compact serialized JWT string
     */
    public String generateToken(Long userId, String email, String role) {

        Date currentDate = new Date();
        Date expirationDate = new Date(currentDate.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("role", role)
                .issuedAt(currentDate)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Parses and cryptographically verifies a JWT, returning the payload claims.
     * Throws JwtException if the token is invalid, signature mismatched, or expired.
     *
     * @param token Compact serialized JWT string
     * @return Verified Claims payload
     */
    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts the user ID (subject) from a token.
     *
     * @param token JWT token
     * @return User ID as Long
     */
    public Long extractUserId(String token) {
        return Long.parseLong(extractAllClaims(token).getSubject());
    }

    /**
     * Extracts the email claim from a token.
     *
     * @param token JWT token
     * @return Email string
     */
    public String extractEmail(String token) {
        return extractAllClaims(token).get("email", String.class);
    }

    /**
     * Extracts the role claim from a token.
     *
     * @param token JWT token
     * @return Role string (e.g. STUDENT, ADMIN)
     */
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    /**
     * Returns the configured token expiration time-to-live in milliseconds.
     *
     * @return Duration in milliseconds
     */
    public long getExpirationInMillis() {
        return jwtExpiration;
    }
}
