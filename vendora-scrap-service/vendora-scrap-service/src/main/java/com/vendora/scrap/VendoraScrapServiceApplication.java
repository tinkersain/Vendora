package com.vendora.scrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * ============================================================================
 * VENDORA SCRAP SERVICE - SPRING BOOT MAIN ENTRY POINT
 * ============================================================================
 * 
 * ROLE & ARCHITECTURAL OVERVIEW:
 * ----------------------------------------------------------------------------
 * The Scrap Service is responsible for campus sustainability and recyclable
 * scrap collection workflows within the Vendora microservice architecture.
 *
 * KEY RESPONSIBILITIES:
 * 1. Scrap Request Submissions:
 *    - Students submit recyclable material requests (paper, plastic, metal,
 *      cardboard, glass, e-waste, etc.) specifying estimated quantity, unit,
 *      and physical campus pickup location.
 * 2. Collection Logistics & Scheduling:
 *    - Administrative assignment of collection staff / campus recyclers.
 * 3. Lifecycle Status Progression:
 *    - PENDING -> ASSIGNED -> PICKUP_IN_PROGRESS -> COLLECTED -> CLOSED.
 *    - Cancellation permissions for request owners prior to collection dispatch.
 * 4. Microservice Service Discovery:
 *    - Registers itself with Netflix Eureka so the API Gateway can dynamically
 *      route scrap requests to this service.
 * ============================================================================
 */
@SpringBootApplication
@EnableDiscoveryClient
public class VendoraScrapServiceApplication {

    /**
     * Java application entry point. Starts the embedded Tomcat servlet engine
     * and initializes the Spring application context and all configured beans.
     *
     * @param args Command-line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(VendoraScrapServiceApplication.class, args);
    }
}
