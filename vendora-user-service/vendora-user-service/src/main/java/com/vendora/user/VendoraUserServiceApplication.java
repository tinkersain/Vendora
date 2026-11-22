package com.vendora.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================================
 * VENDORA USER SERVICE APPLICATION ENTRY POINT
 * ============================================================================
 * Manages campus user profiles, account registration, role assignments,
 * password hashing, and campus representative application workflows.
 *
 * Concepts for Beginners:
 * - Microservice Boundary: This service encapsulates the `users` and
 *   `app_representatives` MySQL tables. Other microservices query user info via
 *   OpenFeign or inspect forwarded Gateway identity headers.
 * - @SpringBootApplication: Starts Spring's IoC container and boots Tomcat on port 8081.
 * ============================================================================
 */
@SpringBootApplication
public class VendoraUserServiceApplication {

    /**
     * Java entry point to launch the Spring Boot application.
     *
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(VendoraUserServiceApplication.class, args);
    }
}
