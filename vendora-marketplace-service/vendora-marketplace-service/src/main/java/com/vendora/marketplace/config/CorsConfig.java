package com.vendora.marketplace.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ============================================================================
 * CROSS-ORIGIN RESOURCE SHARING (CORS) CONFIGURATION
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Configures browser security rules for direct cross-origin calls to the
 * Marketplace Service during local development and testing.
 * ============================================================================
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * Configures allowed origins for cross-origin browser requests.
     *
     * @param registry Spring MVC CorsRegistry
     */
    @Override
    @SuppressWarnings("java:S5122")
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("http://localhost:[*]", "http://127.0.0.1:[*]")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false);
    }
}
