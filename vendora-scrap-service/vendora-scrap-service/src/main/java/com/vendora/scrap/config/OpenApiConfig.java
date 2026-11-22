package com.vendora.scrap.config;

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
 * Configures interactive Swagger documentation available at:
 * http://localhost:8085/swagger-ui/index.html or routed through the API Gateway.
 *
 * Configures:
 * 1. Title, Description, and Version metadata.
 * 2. Available gateway and service server ports.
 * 3. JWT Bearer token authentication header for Swagger testing.
 * ============================================================================
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates and registers the custom OpenAPI configuration bean in Spring context.
     *
     * @return OpenAPI configuration object
     */
    @Bean
    public OpenAPI scrapServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Vendora Scrap Hub Service API")
                        .description("Recyclable Material Collection Coordination APIs")
                        .version("1.0.0"))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("API Gateway (Port 8080)"),
                        new Server().url("http://localhost:8085").description("Direct Scrap Service (Port 8085)"),
                        new Server().url("/").description("Current Server (Relative)")
                ))
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme()
                                .name("BearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT token obtained from /api/auth/login")));
    }
}
