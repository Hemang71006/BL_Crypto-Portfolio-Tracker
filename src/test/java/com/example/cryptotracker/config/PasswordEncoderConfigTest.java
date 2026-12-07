package com.example.cryptotracker.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Verifies the BCrypt password encoder configuration used during registration.
 * The tests cover hash format, non-reversible storage, correct and incorrect
 * password matching, and the random salt behavior of BCrypt.
 */
class PasswordEncoderConfigTest {

    private final PasswordEncoder passwordEncoder = new PasswordEncoderConfig().passwordEncoder();

    /**
     * Verifies that encodes values use the BCrypt format.
     */
    @Test
    void producesBcryptHash() {
        assertThat(passwordEncoder.encode("secret123")).startsWith("$2");
    }

    /**
     * Verifies that the stored value is not the raw password.
     */
    @Test
    void hashDoesNotExposeRawPassword() {
        assertThat(passwordEncoder.encode("secret123")).isNotEqualTo("secret123");
    }

    /**
     * Verifies that a correct password matches its hash.
     */
    @Test
    void matchesCorrectPassword() {
        String hash = passwordEncoder.encode("secret123");

        assertThat(passwordEncoder.matches("secret123", hash)).isTrue();
    }

    /**
     * Verifies that an incorrect password is rejected.
     */
    @Test
    void rejectsIncorrectPassword() {
        String hash = passwordEncoder.encode("secret123");

        assertThat(passwordEncoder.matches("wrong-password", hash)).isFalse();
    }

    /**
     * Verifies that BCrypt salts each hash independently.
     */
    @Test
    void usesRandomSaltForEachHash() {
        String firstHash = passwordEncoder.encode("secret123");
        String secondHash = passwordEncoder.encode("secret123");

        assertThat(firstHash).isNotEqualTo(secondHash);
    }
}
