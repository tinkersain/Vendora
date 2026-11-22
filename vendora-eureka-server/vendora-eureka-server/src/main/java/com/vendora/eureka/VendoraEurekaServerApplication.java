package com.vendora.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * =========================================================================================
 * VENDORA EUREKA SERVER (SERVICE DISCOVERY REGISTRY)
 * =========================================================================================
 * 
 * Purpose and Architectural Role:
 * --------------------------------
 * This class serves as the central telephone book / service discovery registry for the
 * entire Vendora microservices ecosystem, listening on default port 8761.
 * 
 * How Service Discovery Works:
 * 1. Every microservice in Vendora (User, Auth, Marketplace, Scrap, Payment, Helpdesk, Gateway)
 *    registers itself with Eureka upon startup, advertising its service name, IP address, and port.
 * 2. Services send periodic heartbeats (renewals every 30 seconds) to inform Eureka they are healthy (UP).
 * 3. The API Gateway and inter-service Feign clients query Eureka dynamically to locate instances
 *    (e.g., resolving "lb://VENDORA-USER-SERVICE" to "http://127.0.0.1:8081") without hardcoded IPs.
 * 
 * Key Annotations:
 * - @SpringBootApplication: Meta-annotation that bundles:
 *     1. @Configuration: Tags the class as a source of bean definitions.
 *     2. @EnableAutoConfiguration: Tells Spring Boot to automatically configure beans based on classpath.
 *     3. @ComponentScan: Scans the com.vendora.eureka package for Spring components, services, and beans.
 * - @EnableEurekaServer: Activates the Spring Cloud Netflix Eureka Server configuration, setting up
 *   the in-memory registry, peer replication controllers, and the interactive web dashboard at http://localhost:8761.
 */
@SpringBootApplication
@EnableEurekaServer
public class VendoraEurekaServerApplication {

    /**
     * Standard Java main method that acts as the entry point for starting the Eureka Server.
     * 
     * @param args Command-line arguments passed to the application at launch.
     */
    public static void main(String[] args) {
        // Launches the Spring application context, starts the embedded web container (Tomcat on port 8761),
        // initializes Eureka's PeerAwareInstanceRegistry, and activates the web dashboard.
        SpringApplication.run(VendoraEurekaServerApplication.class, args);
    }
}
