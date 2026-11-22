package com.vendora.helpdesk.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

/**
 * ============================================================================
 * OPENAPI & SWAGGER UI DOCUMENTATION CONFIGURATION
 * ============================================================================
 * 
 * ROLE & PURPOSE:
 * ----------------------------------------------------------------------------
 * Configures interactive Swagger UI documentation available at:
 * http://localhost:8084/swagger-ui/index.html or via the API Gateway.
 *
 * It configures:
 * 1. API Title, Description, and Version metadata.
 * 2. Gateway vs Direct service server URL environments.
 * 3. Bearer Token (JWT) authorization scheme for testing protected endpoints.
 * ============================================================================
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates and registers the custom OpenAPI configuration bean in Spring context.
     *
     * @return OpenAPI configuration object with security schemes and servers
     */
    @Bean
    public OpenAPI helpdeskServiceOpenAPI() {
        return new OpenAPI()
                // Metadata displayed on top of the Swagger UI documentation page
                .info(new Info()
                        .title("Vendora Helpdesk Service API")
                        .description("Campus Facilities, Maintenance Ticketing, Staff Assignment, and Resolution Thread APIs")
                        .version("1.0.0"))
                // List of server routes where requests can be dispatched from Swagger UI
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("API Gateway (Port 8080)"),
                        new Server().url("http://localhost:8084").description("Direct Helpdesk Service (Port 8084)"),
                        new Server().url("/").description("Current Server (Relative)")
                ))
                // Apply JWT Bearer token authentication globally across documentation
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                // Define the BearerAuth scheme details
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme()
                                .name("BearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT token obtained from /api/auth/login")));
    }
}
