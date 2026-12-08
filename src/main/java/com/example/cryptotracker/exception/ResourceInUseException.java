package com.example.cryptotracker.exception;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Thrown when a delete operation is blocked because other records still refer
 * to the requested resource, such as a coin used by holdings, prices, alerts,
 * transactions or watchlists. The global exception handler translates it into
 * an HTTP 409 Conflict response without deleting dependent data.
 */
public class ResourceInUseException extends RuntimeException {

    /**
     * Creates an exception with a message suitable for an API response.
     *
     * @param message description of the blocking references
     */
    public ResourceInUseException(String message) {
        super(message);
    }
}
