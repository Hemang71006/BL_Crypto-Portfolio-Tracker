package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.cryptotracker.dto.request.UserRegisterRequest;
import com.example.cryptotracker.dto.request.UserUpdateRequest;
import com.example.cryptotracker.dto.response.UserResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.User;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.impl.UserServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the UserService business rules. They verify password hashing,
 * email normalization, duplicate protection, profile updates, deletion and the
 * not-found behavior without starting a Spring context or MongoDB.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    /**
     * Verifies that registration hashes the password and returns a profile.
     */
    @Test
    void registerPersistsHashedPasswordAndReturnsProfile() {
        UserRegisterRequest request = new UserRegisterRequest(" Ravi ", " Ravi@Mail.com ", "password123");

        when(userRepository.existsByEmail("ravi@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId("u1");
            return saved;
        });

        UserResponse response = userService.register(request);

        assertThat(response.id()).isEqualTo("u1");
        assertThat(response.name()).isEqualTo("Ravi");
        assertThat(response.email()).isEqualTo("ravi@mail.com");

        // Capture the saved document to prove the raw password was never stored.
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("bcrypt-hash");
        assertThat(captor.getValue().getPassword()).isNotEqualTo("password123");
        verify(passwordEncoder).encode("password123");
    }

    /**
     * Verifies that a multibyte password within the 72-byte limit is hashed
     * unchanged by the configured BCrypt encoder.
     */
    @Test
    void registerHashesMultibytePasswordWithinByteLimit() {
        String password = "é".repeat(36);

        when(userRepository.existsByEmail("ravi@mail.com")).thenReturn(false);
        when(passwordEncoder.encode(password)).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId("u1");
            return saved;
        });

        userService.register(new UserRegisterRequest("Ravi", "ravi@mail.com", password));

        verify(passwordEncoder).encode(password);
    }

    /**
     * Verifies that registration rejects an email that already exists.
     */
    @Test
    void registerRejectsExistingEmail() {
        when(userRepository.existsByEmail("ravi@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(
                new UserRegisterRequest("Ravi", "ravi@mail.com", "password123")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("ravi@mail.com")
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    /**
     * Verifies that a MongoDB unique-index violation becomes a domain conflict.
     */
    @Test
    void registerTranslatesDuplicateKeyException() {
        when(userRepository.existsByEmail("ravi@mail.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenThrow(new DuplicateKeyException("duplicate"));

        assertThatThrownBy(() -> userService.register(
                new UserRegisterRequest("Ravi", "ravi@mail.com", "password123")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    /**
     * Verifies that a profile can be retrieved by id.
     */
    @Test
    void getByIdReturnsProfile() {
        User stored = user("u1", "Ravi", "ravi@mail.com");
        when(userRepository.findById("u1")).thenReturn(Optional.of(stored));

        UserResponse response = userService.getById("u1");

        assertThat(response.id()).isEqualTo("u1");
        assertThat(response.name()).isEqualTo("Ravi");
        assertThat(response.email()).isEqualTo("ravi@mail.com");
        assertThat(response.createdAt()).isEqualTo(stored.getCreatedAt());
    }

    /**
     * Verifies that a missing profile raises the not-found exception.
     */
    @Test
    void getByIdThrowsWhenUserDoesNotExist() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Verifies that an update changes the name and normalizes the email.
     */
    @Test
    void updateChangesProfileFields() {
        User stored = user("u1", "Ravi", "ravi@mail.com");
        when(userRepository.findById("u1")).thenReturn(Optional.of(stored));
        when(userRepository.existsByEmail("new@mail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.update(
                "u1",
                new UserUpdateRequest("Ravi Kumar", " NEW@Mail.com "));

        assertThat(response.name()).isEqualTo("Ravi Kumar");
        assertThat(response.email()).isEqualTo("new@mail.com");
        verify(userRepository).save(stored);
    }

    /**
     * Verifies that an update cannot take another user's email address.
     */
    @Test
    void updateRejectsEmailUsedByAnotherUser() {
        User stored = user("u1", "Ravi", "ravi@mail.com");
        when(userRepository.findById("u1")).thenReturn(Optional.of(stored));
        when(userRepository.existsByEmail("taken@mail.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.update(
                "u1",
                new UserUpdateRequest("Ravi", "taken@mail.com")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("taken@mail.com");

        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * Verifies that keeping the same email avoids an unnecessary uniqueness query.
     */
    @Test
    void updateAllowsUnchangedEmail() {
        User stored = user("u1", "Ravi", "ravi@mail.com");
        when(userRepository.findById("u1")).thenReturn(Optional.of(stored));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.update("u1", new UserUpdateRequest("Ravi Kumar", "ravi@mail.com"));

        verify(userRepository, never()).existsByEmail(anyString());
        assertThat(stored.getName()).isEqualTo("Ravi Kumar");
    }

    /**
     * Verifies that an existing user is deleted.
     */
    @Test
    void deleteRemovesExistingUser() {
        User stored = user("u1", "Ravi", "ravi@mail.com");
        when(userRepository.findById("u1")).thenReturn(Optional.of(stored));

        userService.delete("u1");

        verify(userRepository).delete(stored);
    }

    /**
     * Verifies that deleting a missing user raises the not-found exception.
     */
    @Test
    void deleteThrowsWhenUserDoesNotExist() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.delete("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");

        verify(userRepository, never()).delete(any(User.class));
    }

    /**
     * Builds a persisted-style user for service tests.
     *
     * @param id    document id
     * @param name  display name
     * @param email email address
     * @return a user document
     */
    private User user(String id, String name, String email) {
        User user = new User(name, email, "bcrypt-hash", LocalDateTime.of(2026, 12, 7, 10, 0));
        user.setId(id);
        return user;
    }
}
