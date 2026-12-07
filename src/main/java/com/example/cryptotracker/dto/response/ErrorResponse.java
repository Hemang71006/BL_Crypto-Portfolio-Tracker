package com.example.cryptotracker.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Standard error payload returned by the centralized exception handler.
 * It carries the HTTP status, a human-readable message, the request path and
 * optional field-level validation errors. Null fields are omitted from JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors) {
}
