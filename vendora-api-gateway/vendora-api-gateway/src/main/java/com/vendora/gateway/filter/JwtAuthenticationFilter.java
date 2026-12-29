package com.vendora.gateway.filter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.boot.json.JsonWriter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.vendora.gateway.service.JwtService;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import reactor.core.publisher.Mono;

/**
 * =========================================================================================
 * GATEWAY GLOBAL JWT AUTHENTICATION & IDENTITY PROPAGATION FILTER
 * =========================================================================================
 * 
 * Purpose and Architectural Role:
 * --------------------------------
 * This reactive GlobalFilter intercepts every single HTTP request passing through the API Gateway.
 * It enforces perimeter zero-trust security before requests are dispatched to downstream microservices.
 * 
 * Key Responsibilities:
 * 1. CORS Preflight Handling: Automatically allows HTTP OPTIONS requests to pass uninhibited so
 *    browsers can negotiate cross-origin communication without authentication blocks.
 * 2. Public Whitelisting: Bypasses authentication for public endpoints (login, registration, actuator, swagger).
 * 3. Token Verification: Extracts the "Bearer <token>" header and verifies its HMAC-SHA256 signature and expiration.
 * 4. Anti-Spoofing & Header Sanitization: Strips any caller-supplied X-User-* headers to prevent privilege
 *    escalation attacks, and injects verified, trusted headers (X-User-Id, X-User-Email, X-User-Role).
 * 5. Standardized Error Response: Returns consistent JSON ErrorResponses matching downstream microservices
 *    when authentication fails, returning HTTP 401 Unauthorized.
 * 
 * Filter Precedence:
 * - Implements Ordered with getOrder() = -1 to ensure it executes ahead of downstream routing filters.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtService jwtService;

    /**
     * Constructor injection for the gateway's JwtService.
     * 
     * @param jwtService The cryptographic JWT utility service.
     */
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    /**
     * Core reactive filter execution method for incoming ServerWebExchange requests.
     * 
     * @param exchange The reactive HTTP request/response exchange context.
     * @param chain    The gateway filter chain for passing requests to next filters.
     * @return Mono<Void> indicating request completion or asynchronous processing.
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();

        // 1. Allow CORS preflight requests without requiring a token
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return chain.filter(exchange);
        }

        // 2. Allow whitelisted public endpoints (login, registration, swagger, actuator)
        if (isPublicEndpoint(path, method)) {
            return chain.filter(exchange);
        }

        // 3. Extract the Authorization header from the incoming request
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        // 4. Validate that the Authorization header is present and begins with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing or invalid Authorization header", path);
        }

        // Strip the 7-character "Bearer " prefix to isolate the raw compact JWT string
        String token = authHeader.substring(7);

        try {
            // 5. Cryptographically validate the token's HMAC-SHA256 signature and expiration
            Claims claims = jwtService.validateToken(token);

            // 6. Extract user identity claims from the decoded token body
            Long userId = jwtService.extractUserId(claims);
            String email = jwtService.extractEmail(claims);
            String role = jwtService.extractRole(claims);

            // Reject tokens with missing essential claims
            if (email == null || role == null) {
                return unauthorized(exchange, "Invalid token claims", path);
            }

            // 7. Anti-Spoofing: Remove any client-supplied identity headers and inject trusted values
            ServerHttpRequest modifiedRequest = exchange.getRequest()
                    .mutate()
                    .headers(headers -> {
                        // Strip any spoofed headers sent by the client
                        headers.remove("X-User-Id");
                        headers.remove("X-User-Email");
                        headers.remove("X-User-Role");

                        // Inject trusted identity headers extracted directly from verified JWT claims
                        headers.set("X-User-Id", String.valueOf(userId));
                        headers.set("X-User-Email", email);
                        headers.set("X-User-Role", role);
                    })
                    .build();

            // Rebuild the exchange with the mutated, sanitized request
            ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(modifiedRequest)
                    .build();

            // Forward the sanitized request downstream to the target microservice
            return chain.filter(modifiedExchange);

        } catch (JwtException | IllegalArgumentException ex) {
            // Catches ExpiredJwtException, SignatureException, MalformedJwtException, and IllegalArgumentException
            return unauthorized(exchange, "Invalid or expired JWT token: " + ex.getMessage(), path);
        }
    }

    /**
     * Determines whether a given request path and HTTP method is public and exempt from token checks.
     * 
     * @param path   The requested URI path string.
     * @param method The HTTP request method (e.g. GET, POST).
     * @return true if public, false if authentication is required.
     */
    private boolean isPublicEndpoint(String path, String method) {
        // Public registration and login endpoints
        if ("POST".equalsIgnoreCase(method)
                && ("/api/auth/login".equals(path) || "/api/registration/register".equals(path))) {
            return true;
        }

        // Public infrastructure and documentation endpoints
        return path.startsWith("/actuator")
                || path.contains("/swagger-ui")
                || path.contains("/v3/api-docs")
                || path.endsWith("/swagger-ui.html")
                || path.equals("/favicon.ico");
    }

    /**
     * Helper method to generate and return a standardized JSON HTTP 401 Unauthorized response.
     * Writes the matching ErrorResponse JSON directly to the reactive ServerHttpResponse DataBuffer.
     * 
     * @param exchange The reactive ServerWebExchange.
     * @param message  Descriptive error reason.
     * @param path     The URI path requested by the client.
     * @return Mono<Void> representing the written response.
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message, String path) {
        // Set HTTP status code to 401 Unauthorized
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        // Set response Content-Type to application/json
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // Format current timestamp in ISO-8601 format
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // JsonWriter escapes quotes and line breaks, so the response is always valid JSON
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("timestamp", timestamp);
        error.put("status", 401);
        error.put("error", "Unauthorized");
        error.put("message", message);
        error.put("path", path);
        String body = JsonWriter.standard().writeToString(error);

        // Wrap JSON bytes in a reactive Spring DataBuffer and write to the response
        byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        org.springframework.core.io.buffer.DataBuffer buffer = exchange.getResponse()
                .bufferFactory()
                .wrap(bytes);

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    /**
     * Returns the execution order of this filter in the Spring Cloud Gateway filter chain.
     * Returning -1 ensures this authentication filter executes before standard routing filters.
     * 
     * @return Filter order (-1).
     */
    @Override
    public int getOrder() {
        return -1;
    }
}
