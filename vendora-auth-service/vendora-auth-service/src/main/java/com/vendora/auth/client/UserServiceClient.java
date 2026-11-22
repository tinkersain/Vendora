package com.vendora.auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.vendora.auth.dto.AuthUserDetails;

/**
 * ============================================================================
 * USER SERVICE OPENFEIGN CLIENT
 * ============================================================================
 * Declarative HTTP REST client that communicates with the User Service to fetch
 * user credentials, hashed passwords, account status, and role info for login verification.
 *
 * Concepts for Beginners:
 * - Spring Cloud OpenFeign: Eliminates the need to write low-level RestTemplate or WebClient code.
 *   Spring creates a dynamic HTTP proxy implementation at runtime based on this interface.
 * - Service Discovery Integration: `name = "VENDORA-USER-SERVICE"` resolves the actual host
 *   and port through Netflix Eureka dynamically, supporting auto-scaling and load balancing.
 * - Service Secret Security Header: Protects internal endpoints from external public access;
 *   only internal microservices knowing the secret can call `/internal/users/auth-details`.
 * ============================================================================
 */
@FeignClient(name = "VENDORA-USER-SERVICE")
public interface UserServiceClient {

    /**
     * Calls the internal endpoint of User Service to retrieve security credentials for a user.
     *
     * @param email User's login email address
     * @param serviceSecret Pre-shared internal secret header for inter-service security
     * @return AuthUserDetails containing password hash, account status, and role
     */
    @GetMapping("/internal/users/auth-details")
    AuthUserDetails getUserByEmail(
            @RequestParam("email") String email,
            @RequestHeader("X-Service-Secret") String serviceSecret);
}
