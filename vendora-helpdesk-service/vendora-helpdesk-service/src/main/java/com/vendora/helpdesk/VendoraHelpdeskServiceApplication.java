package com.vendora.helpdesk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * ============================================================================
 * VENDORA HELPDESK SERVICE - SPRING BOOT MAIN ENTRY POINT
 * ============================================================================
 * 
 * ROLE & ARCHITECTURAL OVERVIEW:
 * ----------------------------------------------------------------------------
 * The Helpdesk Service is responsible for campus facility maintenance and
 * support ticketing within the Vendora campus ecosystem.
 *
 * KEY RESPONSIBILITIES:
 * 1. Ticket Lifecycle Management:
 *    - Creation of maintenance issues (electrical, plumbing, wifi, lab gear, etc.).
 *    - State machine transitions (OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED).
 *    - Ticket cancellation by students or facility administrators.
 * 2. Staff Work Allocation:
 *    - Assigning maintenance staff technicians to specific tickets.
 * 3. Discussion & Resolution Audit Trail:
 *    - Threaded comments between students and technicians.
 *    - Internal notes visible only to facility maintenance staff and administrators.
 * 4. Microservice Discovery:
 *    - Registers itself with Netflix Eureka Service Registry on boot.
 *
 * ANNOTATIONS EXPLAINED:
 * - @SpringBootApplication: Meta-annotation combining @Configuration,
 *   @EnableAutoConfiguration, and @ComponentScan for Spring beans in this package.
 * - @EnableDiscoveryClient: Registers this service as "vendora-helpdesk-service"
 *   with Eureka server so the API Gateway can discover and route traffic to it.
 * ============================================================================
 */
@SpringBootApplication
@EnableDiscoveryClient
public class VendoraHelpdeskServiceApplication {

    /**
     * Java main entry point that starts the embedded Tomcat server and
     * initializes the Spring ApplicationContext.
     *
     * @param args Command-line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(VendoraHelpdeskServiceApplication.class, args);
    }
}
