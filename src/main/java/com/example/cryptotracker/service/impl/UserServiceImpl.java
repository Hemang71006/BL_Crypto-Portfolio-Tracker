package com.example.cryptotracker.service.impl;

import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.UserRegisterRequest;
import com.example.cryptotracker.dto.request.UserUpdateRequest;
import com.example.cryptotracker.dto.response.UserResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.User;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.UserService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the UserService contract. It normalizes email addresses,
 * hashes passwords with BCrypt, enforces email uniqueness and maps MongoDB
 * documents to API response DTOs so password hashes are never exposed.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates the service with its required dependencies.
     *
     * @param userRepository  MongoDB repository for users
     * @param passwordEncoder BCrypt password encoder
     */
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user after validating email uniqueness and hashing the
     * supplied password.
     *
     * @param request validated registration request
     * @return the created profile without sensitive fields
     */
    @Override
    public UserResponse register(UserRegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        // Reject duplicates early with a clear message for the client.
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw duplicateEmail(normalizedEmail);
        }

        User user = new User(
                request.name().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                LocalDateTime.now());

        try {
            // The unique MongoDB index also protects against concurrent registrations.
            user = userRepository.save(user);
        } catch (DuplicateKeyException exception) {
            throw duplicateEmail(normalizedEmail);
        }

        return mapToResponse(user);
    }

    /**
     * Retrieves a single user profile by MongoDB document id.
     *
     * @param id user document id
     * @return the matching profile without sensitive fields
     */
    @Override
    public UserResponse getById(String id) {
        return mapToResponse(findUser(id));
    }

    /**
     * Updates the editable profile fields of an existing user.
     *
     * @param id      user document id
     * @param request validated update request
     * @return the updated profile without sensitive fields
     */
    @Override
    public UserResponse update(String id, UserUpdateRequest request) {
        User user = findUser(id);
        String normalizedEmail = normalizeEmail(request.email());

        // Only check uniqueness when the email actually changes.
        if (!normalizedEmail.equals(user.getEmail()) && userRepository.existsByEmail(normalizedEmail)) {
            throw duplicateEmail(normalizedEmail);
        }

        user.setName(request.name().trim());
        user.setEmail(normalizedEmail);

        try {
            user = userRepository.save(user);
        } catch (DuplicateKeyException exception) {
            throw duplicateEmail(normalizedEmail);
        }

        return mapToResponse(user);
    }

    /**
     * Deletes a user profile after confirming that it exists.
     *
     * @param id user document id
     */
    @Override
    public void delete(String id) {
        User user = findUser(id);
        userRepository.delete(user);
    }

    /**
     * Loads a user or raises the shared not-found exception.
     *
     * @param id user document id
     * @return the persisted user document
     */
    private User findUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id '" + id + "'"));
    }

    /**
     * Normalizes email addresses so uniqueness is case-insensitive and stable.
     *
     * @param email raw email from the request
     * @return trimmed, lower-case email
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Converts a user document into the public API representation.
     *
     * @param user persisted user document
     * @return response DTO without the password hash
     */
    private UserResponse mapToResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }

    /**
     * Builds the standard duplicate-email exception.
     *
     * @param email the conflicting email address
     * @return a duplicate-resource exception
     */
    private DuplicateResourceException duplicateEmail(String email) {
        return new DuplicateResourceException("A user with email '" + email + "' already exists");
    }
}
