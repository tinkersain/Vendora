package com.vendora.payment.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ============================================================================
 * CROSS-ORIGIN RESOURCE SHARING (CORS) CONFIGURATION
 * ============================================================================
 * Defines browser security rules for direct cross-origin calls to the Payment Service.
 *
 * Concepts for Beginners:
 * - CORS: A browser security mechanism that blocks web pages running on one origin
 *   (e.g., http://localhost:3000) from making HTTP requests to a different backend origin
 *   (e.g., http://localhost:8086) unless permitted by response headers.
 * - @Configuration: Signals to Spring that this class contains application configuration beans.
 * - WebMvcConfigurer: Spring MVC interface allowing customized HTTP routing, CORS, and interceptors.
 * ============================================================================
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * Configures allowed origins, HTTP methods, and headers for all endpoints.
     */
    @Override
    @SuppressWarnings("java:S5122")
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // Allow local development frontends (React, Angular, Vue, Vite, etc.)
                .allowedOriginPatterns("http://localhost:[*]", "http://127.0.0.1:[*]")
                // Allow standard HTTP methods
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                // Allow all standard request headers (Authorization, Content-Type, Idempotency-Key)
                .allowedHeaders("*")
                // Disable credentials because Bearer JWT tokens are passed via Authorization header
                .allowCredentials(false);
    }
}
