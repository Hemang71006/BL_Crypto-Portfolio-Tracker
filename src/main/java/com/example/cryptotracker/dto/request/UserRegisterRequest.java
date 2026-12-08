package com.example.cryptotracker.dto.request;

import com.example.cryptotracker.validation.MaxUtf8Bytes;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body accepted by the user registration endpoint. It contains only
 * the values supplied by the client and applies validation before the service
 * hashes the password and persists the account.
 */
public record UserRegisterRequest(

        // A name is mandatory and bounded to keep stored profiles predictable.
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        // The email is required and must follow a valid email address format.
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid address")
        @Size(max = 254, message = "Email must not exceed 254 characters")
        String email,

        // BCrypt reads at most 72 bytes, so the upper bound is measured in
        // UTF-8 bytes while the minimum remains an eight-character rule.
        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must contain at least 8 characters")
        @MaxUtf8Bytes(value = 72, message = "Password must not exceed 72 UTF-8 bytes")
        String password) {
}
