package com.vendora.scrap.config;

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
 * Configures allowed browser origins, methods, and headers for direct calls
 * to the Scrap Service during local development and testing.
 * ============================================================================
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * Configures allowed origins for cross-origin AJAX/fetch browser requests.
     *
     * @param registry Spring CORS registry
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
