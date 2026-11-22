package com.vendora.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vendora.user.entity.AppRepresentative;

/**
 * ============================================================================
 * APP REPRESENTATIVE REPOSITORY
 * ============================================================================
 * Spring Data JPA repository for the `app_representatives` table.
 * ============================================================================
 */
@Repository
public interface AppRepresentativeRepository extends JpaRepository<AppRepresentative, Long> {

    /**
     * Looks up a representative application by applicant user ID.
     */
    Optional<AppRepresentative> findByUserId(Long userId);

    /**
     * Checks if a representative application already exists for a user.
     */
    boolean existsByUserId(Long userId);
}
