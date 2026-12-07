package com.example.cryptotracker.exception;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Thrown when a requested resource, such as a user profile, does not exist.
 * The global exception handler translates it into an HTTP 404 response.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Creates an exception with a message suitable for an API response.
     *
     * @param message description of the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
