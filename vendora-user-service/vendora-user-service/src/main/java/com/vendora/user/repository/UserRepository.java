package com.vendora.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.user.entity.User;

/**
 * ============================================================================
 * USER REPOSITORY INTERFACE
 * ============================================================================
 * Spring Data JPA repository for the `users` table.
 * ============================================================================
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up user entity by email.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user already exists with the given email.
     */
    boolean existsByEmail(String email);

    /**
     * Checks if a user already exists with the given registration number.
     */
    boolean existsByRegistrationNumber(String registrationNumber);
}
