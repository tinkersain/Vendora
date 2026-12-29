package com.vendora.user.service;

import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
 * USER BUSINESS LOGIC SERVICE
 * ============================================================================
 * Coordinates user registration, duplicate validations, profile queries and updates,
 * password hashing with BCrypt, and account status/role administration.
 *
 * Concepts for Beginners:
 * - Duplicate Detection: Rejects registration if email or campus registration number
 *   already exists in MySQL, returning HTTP 409 CONFLICT.
 * - Password Security: Always encodes raw passwords through BCrypt before persisting;
 *   plaintext passwords are never saved or returned in responses.
 * - Defensive Normalization: Emails and registration numbers are trimmed and case-normalized.
 * ============================================================================
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 1. Register a new user in the platform.
     *
     * @param request Validated user registration request
     * @return UserResponse DTO
     */
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // Check if email already taken
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email is already registered");
        }

        // Validate and normalize optional campus registration number
        String registrationNumber = null;
        if (request.getRegistrationNumber() != null && !request.getRegistrationNumber().isBlank()) {
            registrationNumber = request.getRegistrationNumber().trim().toUpperCase(Locale.ROOT);
            if (userRepository.existsByRegistrationNumber(registrationNumber)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Registration number already exists");
            }
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        user.setRegistrationNumber(registrationNumber);

        // Hash plaintext password using BCrypt
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        // Public registration defaults to student account and ACTIVE status
        user.setRole(Role.STUDENT);
        user.setAccountStatus(AccountStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    /**
     * 2. Retrieve user profile by database ID.
     *
     * @param userId User primary key
     * @return UserResponse DTO
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with ID: " + userId));

        return mapToUserResponse(user);
    }

    /**
     * 3. Update user profile information (Full Name, Phone).
     *
     * @param userId User primary key
     * @param request Update payload
     * @return Updated UserResponse DTO
     */
    @Transactional
    public UserResponse updateUserProfile(Long userId, UserProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with ID: " + userId));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone().trim());
        }

        User updatedUser = userRepository.save(user);
        return mapToUserResponse(updatedUser);
    }

    /**
     * 4. Admin update account status (ACTIVE, SUSPENDED, INACTIVE).
     *
     * @param userId User primary key
     * @param status New AccountStatus
     * @return Updated UserResponse DTO
     */
    @Transactional
    public UserResponse updateAccountStatus(Long userId, AccountStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with ID: " + userId));

        user.setAccountStatus(status);
        return mapToUserResponse(userRepository.save(user));
    }

    /**
     * 5. Update user role (e.g. STUDENT, FACULTY, ADMIN, APP_REPRESENTATIVE).
     *
     * @param userId User primary key
     * @param role Target role
     * @return Updated UserResponse DTO
     */
    @Transactional
    public UserResponse updateUserRole(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with ID: " + userId));

        user.setRole(role);
        return mapToUserResponse(userRepository.save(user));
    }

    /**
     * 6. Retrieve authentication details for Auth Service login verification.
     *
     * @param email User email
     * @return AuthUserDetailsResponse DTO
     */
    @Transactional(readOnly = true)
    public AuthUserDetailsResponse getAuthUserDetails(String email) {

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return new AuthUserDetailsResponse(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole().name(),
                user.getAccountStatus().name()
        );
    }

    /**
     * 7. List users for the admin page, one page at a time, newest first.
     *
     * @param role Only this role, or null for all roles
     * @param status Only this status, or null for all statuses
     * @param page Page number, starting at 0
     * @param size Users per page (at most 100)
     * @return One page of UserResponse DTOs
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> listUsers(Role role, AccountStatus status, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, Math.min(size, 100), Sort.by("id").descending());
        return userRepository.search(role, status, pageRequest).map(this::mapToUserResponse);
    }

    /**
     * 8. Change the user's own password after checking the current one.
     *
     * @param userId User primary key
     * @param request Current and new password
     */
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found with ID: " + userId));

        // Return 400, not 401: the login token is fine, only the typed password is wrong
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        if (request.newPassword().equals(request.currentPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "New password must be different from the current password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    /**
     * Helper: Converts User entity to public-safe UserResponse DTO.
     */
    public UserResponse mapToUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRegistrationNumber(),
                user.getRole(),
                user.getAccountStatus(),
                user.getCreatedAt()
        );
    }
}
