package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.dao.DuplicateKeyException;

import com.example.cryptotracker.model.User;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for UserRepository. They run against an isolated
 * test database, clean up after each test and verify CRUD behavior, derived
 * queries and the database-level unique email index.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    /**
     * Removes test documents so each test starts from a clean collection.
     */
    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    /**
     * Verifies MongoDB assigns an id and persists all user fields.
     */
    @Test
    void saveGeneratesIdAndPersistsFields() {
        User saved = userRepository.save(newUser("ravi@mail.com"));

        assertThat(saved.getId()).isNotBlank();
        Optional<User> loaded = userRepository.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("Ravi");
        assertThat(loaded.get().getEmail()).isEqualTo("ravi@mail.com");
        assertThat(loaded.get().getPassword()).isEqualTo("$2a$10$test-hash");
    }

    /**
     * Verifies the derived findByEmail query returns the matching document.
     */
    @Test
    void findByEmailReturnsMatchingUser() {
        userRepository.save(newUser("ravi@mail.com"));
        userRepository.save(newUser("other@mail.com"));

        Optional<User> found = userRepository.findByEmail("ravi@mail.com");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Ravi");
    }

    /**
     * Verifies existsByEmail returns true for a registered address.
     */
    @Test
    void existsByEmailReturnsTrueForRegisteredAddress() {
        userRepository.save(newUser("ravi@mail.com"));

        assertThat(userRepository.existsByEmail("ravi@mail.com")).isTrue();
    }

    /**
     * Verifies existsByEmail returns false for an unknown address.
     */
    @Test
    void existsByEmailReturnsFalseForUnknownAddress() {
        assertThat(userRepository.existsByEmail("unknown@mail.com")).isFalse();
    }

    /**
     * Verifies deleteById removes only the requested document.
     */
    @Test
    void deleteByIdRemovesUser() {
        User saved = userRepository.save(newUser("ravi@mail.com"));

        userRepository.deleteById(saved.getId());

        assertThat(userRepository.findById(saved.getId())).isEmpty();
    }

    /**
     * Verifies the unique index rejects a second document with the same email.
     */
    @Test
    void duplicateEmailIsRejectedByUniqueIndex() {
        // The unique index is declared by @Indexed and created automatically.
        userRepository.save(newUser("duplicate@mail.com"));

        assertThatThrownBy(() -> userRepository.save(newUser("duplicate@mail.com")))
                .isInstanceOf(DuplicateKeyException.class);
    }

    /**
     * Builds a user document for repository integration tests.
     *
     * @param email email address to persist
     * @return an unsaved user document
     */
    private User newUser(String email) {
        return new User("Ravi", email, "$2a$10$test-hash", LocalDateTime.of(2026, 12, 7, 10, 0));
    }
}
