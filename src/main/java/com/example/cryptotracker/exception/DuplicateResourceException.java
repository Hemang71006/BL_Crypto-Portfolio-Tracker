package com.example.cryptotracker.exception;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Thrown when a create or update operation would violate a uniqueness rule,
 * such as registering an email address that already belongs to another user.
 * The global exception handler translates it into an HTTP 409 response.
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Creates an exception with a message suitable for an API response.
     *
     * @param message description of the duplicated value
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}
