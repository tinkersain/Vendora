package com.vendora.helpdesk.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * ============================================================================
 * CROSS-ORIGIN RESOURCE SHARING (CORS) CONFIGURATION
 * ============================================================================
 * Defines browser security rules for direct cross-origin calls to the Helpdesk Service.
 * ============================================================================
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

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
