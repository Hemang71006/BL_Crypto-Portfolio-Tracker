package com.example.cryptotracker.service;

import com.example.cryptotracker.dto.request.UserRegisterRequest;
import com.example.cryptotracker.dto.request.UserUpdateRequest;
import com.example.cryptotracker.dto.response.UserResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for user registration and profile management. Controllers
 * depend on this abstraction, while UserServiceImpl provides the MongoDB and
 * BCrypt implementation.
 */
public interface UserService {

    /**
     * Registers a new user.
     *
     * @param request validated registration request
     * @return the created profile without sensitive fields
     */
    UserResponse register(UserRegisterRequest request);

    /**
     * Retrieves a user profile by id.
     *
     * @param id user document id
     * @return the matching profile without sensitive fields
     */
    UserResponse getById(String id);

    /**
     * Updates an existing user profile.
     *
     * @param id      user document id
     * @param request validated update request
     * @return the updated profile without sensitive fields
     */
    UserResponse update(String id, UserUpdateRequest request);

    /**
     * Deletes a user profile.
     *
     * @param id user document id
     */
    void delete(String id);
}
