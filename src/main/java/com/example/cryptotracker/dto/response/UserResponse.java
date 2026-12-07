package com.example.cryptotracker.dto.response;

import java.time.LocalDateTime;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Response body returned for user profile operations. The password and its
 * hash are deliberately absent so sensitive credentials can never leak through
 * the REST API.
 */
public record UserResponse(
        String id,
        String name,
        String email,
        LocalDateTime createdAt) {
}
