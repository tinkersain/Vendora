package com.vendora.user.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.vendora.user.entity.AccountStatus;
import com.vendora.user.entity.Role;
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

    /**
     * Returns one page of users. A null role or status means "do not filter by it".
     */
    @Query("select u from User u where (:role is null or u.role = :role) and (:status is null or u.accountStatus = :status)")
    Page<User> search(@Param("role") Role role, @Param("status") AccountStatus status, Pageable pageable);
}
