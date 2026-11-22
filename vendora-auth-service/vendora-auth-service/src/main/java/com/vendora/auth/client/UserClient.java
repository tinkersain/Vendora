package com.vendora.auth.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.auth.dto.AuthUserDetails;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

/**
 * ============================================================================
 * RESILIENT USER CLIENT WRAPPER (RESILIENCE4J CIRCUIT BREAKER)
 * ============================================================================
 * Acts as a fault-tolerant mediator between AuthService and the OpenFeign
 * UserServiceClient communicating with VENDORA-USER-SERVICE.
 *
 * Core Resilience Concepts for Beginners:
 * 1. Circuit Breaker Pattern:
 *    - CLOSED: Normal operation. Feign requests are forwarded directly to User Service.
 *    - OPEN: If downstream failure rate exceeds threshold (e.g., 50%), the breaker trips.
 *      All subsequent calls fail fast immediately without making network calls.
 *    - HALF-OPEN: After a cooldown window (10s), trial requests test if User Service recovered.
 * 2. Fallback Mechanism:
 *    - When the circuit is OPEN or when downstream calls fail (timeouts, HTTP 500s),
 *      Resilience4j automatically executes `getUserByEmailFallback(...)`.
 * 3. Client Error Segregation:
 *    - HTTP 404 Not Found (user does not exist) is treated as a valid query result (returning null),
 *      ensuring normal client typos do NOT falsely trip the system circuit breaker.
 * ============================================================================
 */
@Service
public class UserClient {

    private static final Logger log = LoggerFactory.getLogger(UserClient.class);

    /**
     * Injected OpenFeign declarative client targeting VENDORA-USER-SERVICE via Eureka.
     */
    private final UserServiceClient userServiceClient;

    /**
     * Constructor injection for the underlying Feign client.
     *
     * @param userServiceClient OpenFeign client interface
     */
    public UserClient(UserServiceClient userServiceClient) {
        this.userServiceClient = userServiceClient;
    }

    /**
     * Fetches user authentication credentials with active Circuit Breaker monitoring.
     *
     * @param email The user's registered email address
     * @param serviceSecret Internal pre-shared secret header for microservice authentication
     * @return AuthUserDetails if found, or null if the user does not exist in User Service (404)
     */
    @CircuitBreaker(name = "userServiceCircuitBreaker", fallbackMethod = "getUserByEmailFallback")
    public AuthUserDetails getUserByEmail(String email, String serviceSecret) {
        try {
            // Attempt remote RPC call to User Service via OpenFeign
            return userServiceClient.getUserByEmail(email, serviceSecret);
        } catch (FeignException.NotFound ex) {
            // A 404 indicates the email is unregistered - not a service outage.
            // Returning null prevents client errors from tripping the server's circuit breaker.
            log.debug("User with email {} not found in User Service", email);
            return null;
        }
    }

    /**
     * Fallback method automatically invoked by Resilience4j when:
     * 1. The Circuit Breaker is OPEN (tripped due to repeated downstream failures).
     * 2. An unhandled exception occurs (e.g. 500 Internal Server Error, connection timeout, network partition).
     *
     * @param email Target user email
     * @param serviceSecret Internal secret header
     * @param throwable The root exception that caused the failure
     * @return Never returns normally; throws a standardized ResponseStatusException
     */
    public AuthUserDetails getUserByEmailFallback(String email, String serviceSecret, Throwable throwable) {
        log.error("Circuit Breaker fallback triggered for User Service call. Target email: {}, Root Cause: {}",
                email, throwable.toString());

        // Case 1: If it is already a ResponseStatusException, rethrow as-is
        if (throwable instanceof ResponseStatusException) {
            throw (ResponseStatusException) throwable;
        }

        // Case 2: Circuit is OPEN -> Fast fail to protect thread pool
        if (throwable instanceof CallNotPermittedException) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service is currently unavailable (Circuit Breaker OPEN). Please try again shortly.");
        }

        // Case 3: Downstream server error, connection refused, or timeout
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Unable to communicate with User Service: " + throwable.getMessage());
    }
}
