package com.vendora.user.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.vendora.user.dto.AuthUserDetailsResponse;
import com.vendora.user.dto.ChangePasswordRequest;
import com.vendora.user.dto.UserProfileUpdateRequest;
import com.vendora.user.dto.UserRegistrationRequest;
import com.vendora.user.dto.UserResponse;
import com.vendora.user.entity.AccountStatus;
import com.vendora.user.entity.Role;
import com.vendora.user.entity.User;
import com.vendora.user.repository.UserRepository;

/**
 * ============================================================================
 * UNIT TESTS: USER SERVICE BUSINESS LOGIC
 * ============================================================================
 * Tests user registration, duplicate validations, profile queries, updates,
 * role transitions, and Auth Service credential queries.
 * ============================================================================
 */
class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    @DisplayName("registerUser - Success with full fields")
    void testRegisterUserSuccess() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPhone("9876543210");
        request.setRegistrationNumber("REG123");
        request.setPassword("Secret123");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(userRepository.existsByRegistrationNumber("REG123")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("encodedSecret");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setFullName("John Doe");
        savedUser.setEmail("john@example.com");
        savedUser.setPhone("9876543210");
        savedUser.setRegistrationNumber("REG123");
        savedUser.setPasswordHash("encodedSecret");
        savedUser.setRole(Role.STUDENT);
        savedUser.setAccountStatus(AccountStatus.ACTIVE);

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserResponse response = userService.registerUser(request);

        assertNotNull(response);
        assertEquals("John Doe", response.getFullName());
        assertEquals("john@example.com", response.getEmail());
        assertEquals("9876543210", response.getPhone());
        assertEquals(Role.STUDENT, response.getRole());
        assertEquals(AccountStatus.ACTIVE, response.getAccountStatus());
    }

    @Test
    @DisplayName("registerUser - Success with null phone and blank registration number")
    void testRegisterUser_NullPhoneAndBlankRegNum() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setFullName("Jane Doe");
        request.setEmail("jane@example.com");
        request.setPhone(null);
        request.setRegistrationNumber("   ");
        request.setPassword("Secret123");

        when(userRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret123")).thenReturn("encodedSecret");

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(2L);
            return u;
        });

        UserResponse response = userService.registerUser(request);

        assertNotNull(response);
        assertEquals("Jane Doe", response.getFullName());
        assertNull(response.getPhone());
        assertNull(response.getRegistrationNumber());
    }

    @Test
    @DisplayName("registerUser - Duplicate email throws 409 CONFLICT")
    void testRegisterUserDuplicateEmail() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setPassword("Secret123");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userService.registerUser(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("registerUser - Duplicate registration number throws 409 CONFLICT")
    void testRegisterUserDuplicateRegistrationNumber() {
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setFullName("John Doe");
        request.setEmail("john@example.com");
        request.setRegistrationNumber("REG123");
        request.setPassword("Secret123");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(userRepository.existsByRegistrationNumber("REG123")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userService.registerUser(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("getUserById - Success")
    void testGetUserByIdSuccess() {
        User user = new User();
        user.setId(5L);
        user.setFullName("Alice");
        user.setEmail("alice@vendora.com");
        user.setRole(Role.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        when(userRepository.findById(5L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(5L);
        assertEquals(5L, response.getId());
        assertEquals("Alice", response.getFullName());
    }

    @Test
    @DisplayName("getUserById - NotFound throws 404")
    void testGetUserByIdNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userService.getUserById(99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("updateUserProfile - Updates full name and phone")
    void testUpdateUserProfile() {
        User user = new User();
        user.setId(2L);
        user.setFullName("Bob");
        user.setEmail("bob@vendora.com");
        user.setRole(Role.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileUpdateRequest updateReq = new UserProfileUpdateRequest("Bob Updated", "1234567890");
        UserResponse updated = userService.updateUserProfile(2L, updateReq);

        assertEquals("Bob Updated", updated.getFullName());
        assertEquals("1234567890", updated.getPhone());
    }

    @Test
    @DisplayName("updateUserProfile - Skips null or blank fields")
    void testUpdateUserProfile_BlankFields() {
        User user = new User();
        user.setId(2L);
        user.setFullName("Original Name");
        user.setPhone("9999999999");

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileUpdateRequest updateReq = new UserProfileUpdateRequest("   ", null);
        UserResponse updated = userService.updateUserProfile(2L, updateReq);

        assertEquals("Original Name", updated.getFullName());
        assertEquals("9999999999", updated.getPhone());
    }

    @Test
    @DisplayName("updateAccountStatus - Success")
    void testUpdateAccountStatus() {
        User user = new User();
        user.setId(3L);
        user.setAccountStatus(AccountStatus.ACTIVE);

        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse resp = userService.updateAccountStatus(3L, AccountStatus.SUSPENDED);
        assertEquals(AccountStatus.SUSPENDED, resp.getAccountStatus());
    }

    @Test
    @DisplayName("updateUserRole - Success")
    void testUpdateUserRole() {
        User user = new User();
        user.setId(4L);
        user.setRole(Role.STUDENT);

        when(userRepository.findById(4L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse resp = userService.updateUserRole(4L, Role.FACULTY);
        assertEquals(Role.FACULTY, resp.getRole());
    }

    @Test
    @DisplayName("getAuthUserDetails - Success")
    void testGetAuthUserDetailsSuccess() {
        User user = new User();
        user.setId(10L);
        user.setEmail("auth@vendora.com");
        user.setPasswordHash("hash123");
        user.setRole(Role.FACULTY);
        user.setAccountStatus(AccountStatus.ACTIVE);

        when(userRepository.findByEmail("auth@vendora.com")).thenReturn(Optional.of(user));

        AuthUserDetailsResponse resp = userService.getAuthUserDetails("auth@vendora.com");
        assertEquals(10L, resp.getId());
        assertEquals("FACULTY", resp.getRole());
        assertEquals("ACTIVE", resp.getAccountStatus());
    }

    @Test
    @DisplayName("getAuthUserDetails - NotFound throws 404")
    void testGetAuthUserDetailsNotFound() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userService.getAuthUserDetails("none@vendora.com"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("listUsers - Caps the page size and sorts newest first")
    void testListUsers() {
        User user = new User();
        user.setId(7L);
        PageRequest expected = PageRequest.of(2, 100, Sort.by("id").descending());
        when(userRepository.search(Role.STUDENT, AccountStatus.ACTIVE, expected))
                .thenReturn(new PageImpl<>(List.of(user)));

        var page = userService.listUsers(Role.STUDENT, AccountStatus.ACTIVE, 2, 5000);

        assertEquals(7L, page.getContent().get(0).getId());
    }

    @Test
    @DisplayName("changePassword - Saves the new hash when the current password matches")
    void testChangePassword() {
        User user = userWithPassword();
        when(passwordEncoder.encode("New@1234")).thenReturn("newHash");

        userService.changePassword(2L, new ChangePasswordRequest("Old@1234", "New@1234"));

        assertEquals("newHash", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("changePassword - Wrong or unchanged password throws 400 and saves nothing")
    void testChangePasswordRejected() {
        userWithPassword();

        for (String current : List.of("Wrong@123", "Old@1234")) {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> userService.changePassword(2L, new ChangePasswordRequest(current, "Old@1234")));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }
        verify(userRepository, never()).save(any());
    }

    // A saved user whose current password is "Old@1234"
    private User userWithPassword() {
        User user = new User();
        user.setPasswordHash("oldHash");
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Old@1234", "oldHash")).thenReturn(true);
        return user;
    }
}
