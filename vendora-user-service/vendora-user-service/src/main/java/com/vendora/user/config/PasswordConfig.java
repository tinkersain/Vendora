package com.vendora.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * ============================================================================
 * PASSWORD ENCODER CONFIGURATION
 * ============================================================================
 * Registers the BCryptPasswordEncoder bean used to hash user passwords upon registration.
 *
 * Concepts for Beginners:
 * - BCrypt Algorithm: Automatically generates a random salt and hashes passwords using
 *   an adaptive, one-way cryptographic hashing function to protect against brute-force attacks.
 * ============================================================================
 */
@Configuration
public class PasswordConfig {

    /**
     * Declares the BCrypt password encoder bean for Spring dependency injection.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
