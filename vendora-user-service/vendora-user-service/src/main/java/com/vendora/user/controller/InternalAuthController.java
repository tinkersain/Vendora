package com.vendora.user.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.vendora.user.dto.AuthUserDetailsResponse;
import com.vendora.user.service.UserService;

/**
 * ============================================================================
 * INTERNAL AUTHENTICATION CONTROLLER
 * ============================================================================
 * Exposes a private, secured endpoint called exclusively by Auth Service via Feign.
 *
 * Concepts for Beginners:
 * - Service Secret Security: External public traffic hitting the API Gateway cannot reach
 *   `/internal/**` endpoints because the Gateway routes only `/api/**`.
 *   Direct callers must supply the secret header `X-Service-Secret` matching the server's key.
 * ============================================================================
 */
@Tag(name = "Internal Auth Controller", description = "Private inter-service endpoints for Auth Service")
@RestController
@RequestMapping("/internal/users")
public class InternalAuthController {

    private final UserService userService;

    @Value("${internal.service.secret:VendoraLocalInternalSecret2026}")
    private String serviceSecret = "VendoraLocalInternalSecret2026";

    public InternalAuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Retrieves credential hash, role, and status for a user by email.
     *
     * @param email User email
     * @param secret Pre-shared inter-service secret header
     * @return AuthUserDetailsResponse DTO
     */
    @Operation(summary = "Fetch user security details (Internal inter-service only)")
    @GetMapping("/auth-details")
    public AuthUserDetailsResponse getAuthDetails(
            @RequestParam String email,
            @Parameter(description = "Internal service secret header")
            @RequestHeader("X-Service-Secret") String secret) {

        // Enforce secret header comparison
        if (!serviceSecret.equals(secret)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Unauthorized service access");
        }

        return userService.getAuthUserDetails(email);
    }
}
