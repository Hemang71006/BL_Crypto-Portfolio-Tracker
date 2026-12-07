package com.example.cryptotracker.exception;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Raised when an authenticated user tries to modify a resource owned by a
 * different user. The global handler maps it to HTTP 403 Forbidden.
 */
public class ForbiddenOperationException extends RuntimeException {

    /**
     * Creates the exception with a descriptive message.
     *
     * @param message human-readable explanation
     */
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
