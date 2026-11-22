package com.vendora.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.auth.client.UserClient;
import com.vendora.auth.dto.AuthUserDetails;
import com.vendora.auth.dto.LoginRequest;
import com.vendora.auth.dto.LoginResponse;
import com.vendora.auth.dto.TokenValidationResponse;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

/**
 * ============================================================================
 * UNIT TESTS: AUTHENTICATION SERVICE BUSINESS LOGIC
 * ============================================================================
 * Tests user login flow, password matching, account status checks, resilient
 * UserClient delegation, and JWT validation.
 * ============================================================================
 */
class AuthServiceTest {

    private UserClient userClient;
    private JwtService jwtService;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userClient = mock(UserClient.class);
        jwtService = mock(JwtService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        authService = new AuthService(userClient, jwtService, passwordEncoder);
    }

    @Test
    @DisplayName("login - Successful authentication generates JWT")
    void testLoginSuccess() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@vendora.com");
        req.setPassword("Password123");

        AuthUserDetails user = new AuthUserDetails();
        user.setId(1L);
        user.setEmail("test@vendora.com");
        user.setPasswordHash("hashed_pass");
        user.setRole("STUDENT");
        user.setAccountStatus("ACTIVE");

        when(userClient.getUserByEmail(eq("test@vendora.com"), anyString())).thenReturn(user);
        when(passwordEncoder.matches("Password123", "hashed_pass")).thenReturn(true);
        when(jwtService.generateToken(1L, "test@vendora.com", "STUDENT")).thenReturn("mock-jwt-token");
        when(jwtService.getExpirationInMillis()).thenReturn(3600000L);

        LoginResponse resp = authService.login(req);

        assertNotNull(resp);
        assertEquals("mock-jwt-token", resp.getAccessToken());
        assertEquals(1L, resp.getUserId());
        assertEquals("test@vendora.com", resp.getEmail());
        assertEquals("STUDENT", resp.getRole());
    }

    @Test
    @DisplayName("login - Throws 401 Unauthorized when password does not match")
    void testLoginInvalidPassword() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@vendora.com");
        req.setPassword("WrongPassword");

        AuthUserDetails user = new AuthUserDetails();
        user.setId(1L);
        user.setEmail("test@vendora.com");
        user.setPasswordHash("hashed_pass");
        user.setRole("STUDENT");
        user.setAccountStatus("ACTIVE");

        when(userClient.getUserByEmail(eq("test@vendora.com"), anyString())).thenReturn(user);
        when(passwordEncoder.matches("WrongPassword", "hashed_pass")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(req));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    @DisplayName("login - Throws 401 Unauthorized when user client returns null user")
    void testLoginNullUser() {
        LoginRequest req = new LoginRequest();
        req.setEmail("nulluser@vendora.com");
        req.setPassword("Password123");

        when(userClient.getUserByEmail(eq("nulluser@vendora.com"), anyString())).thenReturn(null);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(req));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
    }

    @Test
    @DisplayName("login - Throws 403 Forbidden when account status is not ACTIVE")
    void testLoginInactiveAccount() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@vendora.com");
        req.setPassword("Password123");

        AuthUserDetails user = new AuthUserDetails();
        user.setId(1L);
        user.setEmail("test@vendora.com");
        user.setPasswordHash("hashed_pass");
        user.setRole("STUDENT");
        user.setAccountStatus("SUSPENDED");

        when(userClient.getUserByEmail(eq("test@vendora.com"), anyString())).thenReturn(user);
        when(passwordEncoder.matches("Password123", "hashed_pass")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(req));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    @DisplayName("login - Propagates 503 SERVICE_UNAVAILABLE when UserClient throws circuit breaker outage")
    void testLoginCircuitBreakerOutage() {
        LoginRequest req = new LoginRequest();
        req.setEmail("test@vendora.com");
        req.setPassword("Password123");

        when(userClient.getUserByEmail(anyString(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User Service circuit breaker OPEN"));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> authService.login(req));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
    }

    @Test
    @DisplayName("validateToken - Returns valid payload when token is authentic and active")
    void testValidateTokenValid() {
        String authHeader = "Bearer valid.jwt.token";

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("10");
        when(claims.get("email", String.class)).thenReturn("valid@vendora.com");
        when(claims.get("role", String.class)).thenReturn("ADMIN");

        when(jwtService.extractAllClaims("valid.jwt.token")).thenReturn(claims);

        TokenValidationResponse resp = authService.validateToken(authHeader);

        assertNotNull(resp);
        assertTrue(resp.isValid());
        assertEquals(10L, resp.getUserId());
        assertEquals("valid@vendora.com", resp.getEmail());
        assertEquals("ADMIN", resp.getRole());
    }

    @Test
    @DisplayName("validateToken - Returns invalid on null or malformed Authorization header")
    void testValidateTokenInvalidHeader() {
        TokenValidationResponse respNull = authService.validateToken(null);
        assertFalse(respNull.isValid());
        assertEquals("Missing or invalid Authorization header", respNull.getMessage());

        TokenValidationResponse respNoBearer = authService.validateToken("Basic dXNlcjpwYXNz");
        assertFalse(respNoBearer.isValid());
        assertEquals("Missing or invalid Authorization header", respNoBearer.getMessage());
    }

    @Test
    @DisplayName("validateToken - Returns invalid when token parsing throws JwtException")
    void testValidateTokenJwtException() {
        String authHeader = "Bearer expired.or.malformed.token";
        when(jwtService.extractAllClaims("expired.or.malformed.token"))
                .thenThrow(new JwtException("Token expired"));

        TokenValidationResponse resp = authService.validateToken(authHeader);

        assertNotNull(resp);
        assertFalse(resp.isValid());
        assertTrue(resp.getMessage().contains("Token expired"));
    }

    @Test
    @DisplayName("validateToken - Returns invalid when subject is not a valid Long ID")
    void testValidateTokenInvalidSubjectNumber() {
        String authHeader = "Bearer token.with.bad.subject";

        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn("not-a-number");
        when(jwtService.extractAllClaims("token.with.bad.subject")).thenReturn(claims);

        TokenValidationResponse resp = authService.validateToken(authHeader);

        assertNotNull(resp);
        assertFalse(resp.isValid());
    }
}
