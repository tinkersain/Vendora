package com.vendora.auth.client;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.auth.dto.AuthUserDetails;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;

/**
 * ============================================================================
 * UNIT TESTS: RESILIENT USER CLIENT WRAPPER & CIRCUIT BREAKER FALLBACK
 * ============================================================================
 * Verifies that:
 * 1. Successful Feign calls return user details correctly.
 * 2. FeignException.NotFound (404) returns null (client error segregation).
 * 3. Fallback method handles ResponseStatusException by rethrowing.
 * 4. Fallback method handles CallNotPermittedException (Circuit Breaker OPEN).
 * 5. Fallback method handles general communication failures (500s / timeouts).
 * ============================================================================
 */
class UserClientTest {

    private UserServiceClient userServiceClient;
    private UserClient userClient;

    @BeforeEach
    void setUp() {
        userServiceClient = mock(UserServiceClient.class);
        userClient = new UserClient(userServiceClient);
    }

    @Test
    @DisplayName("getUserByEmail - Successfully retrieves user from downstream Feign client")
    void testGetUserByEmailSuccess() {
        AuthUserDetails expected = new AuthUserDetails();
        expected.setId(10L);
        expected.setEmail("student@vendora.com");

        when(userServiceClient.getUserByEmail("student@vendora.com", "secret123")).thenReturn(expected);

        AuthUserDetails actual = userClient.getUserByEmail("student@vendora.com", "secret123");

        assertNotNull(actual);
        assertEquals(10L, actual.getId());
        assertEquals("student@vendora.com", actual.getEmail());
    }

    @Test
    @DisplayName("getUserByEmail - Returns null on FeignException.NotFound without tripping circuit")
    void testGetUserByEmailNotFoundReturnsNull() {
        Request feignReq = Request.create(
                Request.HttpMethod.GET,
                "/internal/users/auth-details",
                Collections.emptyMap(),
                null,
                new RequestTemplate()
        );

        when(userServiceClient.getUserByEmail("notfound@vendora.com", "secret123"))
                .thenThrow(new FeignException.NotFound("User Not Found", feignReq, null, null));

        AuthUserDetails actual = userClient.getUserByEmail("notfound@vendora.com", "secret123");

        assertNull(actual);
    }

    @Test
    @DisplayName("getUserByEmailFallback - Rethrows ResponseStatusException as-is")
    void testFallbackRethrowsResponseStatusException() {
        ResponseStatusException initial = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bad Input");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () ->
                userClient.getUserByEmailFallback("test@vendora.com", "secret123", initial)
        );

        assertEquals(HttpStatus.BAD_REQUEST, thrown.getStatusCode());
        assertEquals("Bad Input", thrown.getReason());
    }

    @Test
    @DisplayName("getUserByEmailFallback - Handles CallNotPermittedException when circuit is OPEN")
    void testFallbackHandlesCallNotPermittedException() {
        // Create standard CircuitBreaker instance with defaults to ensure config is fully populated
        CircuitBreaker cb = CircuitBreaker.ofDefaults("userServiceCircuitBreaker");
        CallNotPermittedException openCircuitEx = CallNotPermittedException.createCallNotPermittedException(cb);

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () ->
                userClient.getUserByEmailFallback("test@vendora.com", "secret123", openCircuitEx)
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, thrown.getStatusCode());
        assertNotNull(thrown.getReason());
    }

    @Test
    @DisplayName("getUserByEmailFallback - Handles general downstream exceptions (500 / timeout)")
    void testFallbackHandlesGeneralException() {
        RuntimeException timeoutEx = new RuntimeException("Read timed out");

        ResponseStatusException thrown = assertThrows(ResponseStatusException.class, () ->
                userClient.getUserByEmailFallback("test@vendora.com", "secret123", timeoutEx)
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, thrown.getStatusCode());
        assertNotNull(thrown.getReason());
    }
}
