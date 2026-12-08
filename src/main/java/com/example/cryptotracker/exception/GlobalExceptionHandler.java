package com.example.cryptotracker.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.example.cryptotracker.dto.response.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Centralized exception handling for all REST controllers. It converts domain
 * exceptions, validation failures and malformed JSON into a consistent
 * ErrorResponse with the appropriate HTTP status code.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles missing users, coins, holdings and other resources.
     *
     * @param exception the domain exception
     * @param request   current HTTP request
     * @return a 404 response with a descriptive message
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request, null);
    }

    /**
     * Handles business-level duplicate checks, such as a repeated email.
     *
     * @param exception the domain exception
     * @param request   current HTTP request
     * @return a 409 response with a descriptive message
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(
            DuplicateResourceException exception,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request, null);
    }

    /**
     * Handles attempts to delete a resource that other records still reference.
     *
     * @param exception the domain exception
     * @param request   current HTTP request
     * @return a 409 response explaining the blocking references
     */
    @ExceptionHandler(ResourceInUseException.class)
    public ResponseEntity<ErrorResponse> handleResourceInUse(
            ResourceInUseException exception,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request, null);
    }

    /**
     * Handles a duplicate-key error raised by MongoDB's unique index.
     * This is a safety net for concurrent requests that pass the pre-check.
     *
     * @param exception the database exception
     * @param request   current HTTP request
     * @return a 409 response without exposing database internals
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateKey(
            DuplicateKeyException exception,
            HttpServletRequest request) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "A record with the same unique value already exists",
                request,
                null);
    }

    /**
     * Handles other database integrity violations that are not duplicate keys.
     * This is a safety net so storage-level constraints still produce a stable
     * 409 payload instead of leaking a server error.
     *
     * @param exception the database exception
     * @param request   current HTTP request
     * @return a 409 response without exposing database internals
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {
        return buildResponse(
                HttpStatus.CONFLICT,
                "The request violates a data integrity constraint",
                request,
                null);
    }

    /**
     * Handles attempts to modify a resource owned by another user.
     *
     * @param exception the domain exception
     * @param request   current HTTP request
     * @return a 403 response with a descriptive message
     */
    @ExceptionHandler(ForbiddenOperationException.class)
    public ResponseEntity<ErrorResponse> handleForbiddenOperation(
            ForbiddenOperationException exception,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.FORBIDDEN, exception.getMessage(), request, null);
    }

    /**
     * Handles bean-validation failures on request DTOs.
     *
     * @param exception the validation exception
     * @param request   current HTTP request
     * @return a 400 response containing field-level messages
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationFailure(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        // Keep the first message per field so the response stays concise.
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", request, fieldErrors);
    }

    /**
     * Handles malformed or unreadable JSON request bodies.
     *
     * @param exception the parsing exception
     * @param request   current HTTP request
     * @return a 400 response with a generic message
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Request body is missing or malformed",
                request,
                null);
    }

    /**
     * Handles invalid request parameter values such as a malformed date.
     *
     * @param exception the binding exception
     * @param request   current HTTP request
     * @return a 400 response identifying the invalid parameter
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request) {
        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter '" + exception.getName() + "'",
                request,
                null);
    }

    /**
     * Handles business-level argument errors such as an inverted date range.
     *
     * @param exception the argument exception
     * @param request   current HTTP request
     * @return a 400 response with a descriptive message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request, null);
    }

    /**
     * Builds the shared error payload used by every handler.
     *
     * @param status      HTTP status to return
     * @param message     human-readable error message
     * @param request     current HTTP request
     * @param fieldErrors optional field-level validation errors
     * @return a response entity containing the error payload
     */
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors) {
        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                fieldErrors);

        return ResponseEntity.status(status).body(response);
    }
}
