package com.vendora.auth.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.vendora.auth.service.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ============================================================================
 * JWT AUTHENTICATION FILTER
 * ============================================================================
 * HTTP filter executed once per request to intercept and validate Bearer tokens.
 *
 * Concepts for Beginners:
 * - OncePerRequestFilter: Guarantees this filter is executed exactly once per incoming HTTP request.
 * - SecurityContextHolder: Thread-local storage holding the authenticated principal for the current request.
 * - Filter Chain: If the request provides a valid token, the filter establishes Spring Security
 *   authentication and lets the request proceed down the chain to the controller.
 * ============================================================================
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    /**
     * Constructor injection of JwtService for token verification.
     */
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Core filter logic executed on each incoming HTTP request.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Read the HTTP Authorization header
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Continue downstream if no Bearer token is provided (public routes handled by SecurityConfig)
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract raw token string (omit "Bearer ")
        String token = authorizationHeader.substring(7);

        try {
            // Verify token signature and extract claims
            Claims claims = jwtService.extractAllClaims(token);

            String userId = claims.getSubject();
            String role = claims.get("role", String.class);

            // Reject if token claims are missing required identity attributes
            if (userId == null || role == null || role.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid token claims");
                return;
            }

            // Create Spring Security authentication object with ROLE_ authority
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            // Store authenticated user in Spring Security Context for this thread
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException ex) {
            // Clear any lingering authentication context and return HTTP 401
            SecurityContextHolder.clearContext();

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT token");
            return;
        }

        // Proceed to next filter or controller
        filterChain.doFilter(request, response);
    }
}
