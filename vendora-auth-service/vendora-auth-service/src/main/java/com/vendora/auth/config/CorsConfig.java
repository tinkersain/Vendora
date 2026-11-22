package com.vendora.auth.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ============================================================================
 * CROSS-ORIGIN RESOURCE SHARING (CORS) CONFIGURATION
 * ============================================================================
 * Defines browser security rules for direct cross-origin calls to the Auth Service.
 *
 * Concepts for Beginners:
 * - CORS: Security mechanism enforced by web browsers preventing unauthorized
 *   cross-origin HTTP requests.
 * - Allowed Origins: Permits local development frontend applications running on localhost.
 * - Allowed Methods: Permits GET, POST, PUT, DELETE, PATCH, and OPTIONS preflight requests.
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
                // Allow all standard request headers (Authorization, Content-Type)
                .allowedHeaders("*")
                // Disable credentials because Bearer JWT tokens are passed via Authorization header
                .allowCredentials(false);
    }
}
