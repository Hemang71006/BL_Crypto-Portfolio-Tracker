package com.example.cryptotracker.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.example.cryptotracker.dto.response.ErrorResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the centralized REST exception handler. They verify the HTTP
 * status, error payload and field-level details produced for missing records,
 * duplicate values, validation failures and malformed request bodies.
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request =
            new MockHttpServletRequest("GET", "/users/u1");

    /**
     * Verifies that a missing resource becomes a 404 payload.
     */
    @Test
    void resourceNotFoundMapsToNotFound() {
        ResponseEntity<ErrorResponse> response = handler.handleResourceNotFound(
                new ResourceNotFoundException("User not found with id 'u1'"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(404);
        assertThat(response.getBody().message()).isEqualTo("User not found with id 'u1'");
        assertThat(response.getBody().path()).isEqualTo("/users/u1");
        assertThat(response.getBody().timestamp()).isNotNull();
    }

    /**
     * Verifies that a duplicate resource becomes a 409 payload.
     */
    @Test
    void duplicateResourceMapsToConflict() {
        ResponseEntity<ErrorResponse> response = handler.handleDuplicateResource(
                new DuplicateResourceException("Email already exists"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().message()).isEqualTo("Email already exists");
    }

    /**
     * Verifies that a resource blocked by dependent records becomes a 409.
     */
    @Test
    void resourceInUseMapsToConflict() {
        ResponseEntity<ErrorResponse> response = handler.handleResourceInUse(
                new ResourceInUseException("Coin 'BTC' is referenced by holdings"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().message()).contains("BTC").contains("holdings");
    }

    /**
     * Verifies that a non-duplicate integrity violation becomes a stable 409.
     */
    @Test
    void dataIntegrityViolationMapsToConflict() {
        ResponseEntity<ErrorResponse> response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("constraint failed"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(409);
        assertThat(response.getBody().message())
                .isEqualTo("The request violates a data integrity constraint");
    }

    /**
     * Verifies that a MongoDB duplicate-key error hides database details.
     */
    @Test
    void duplicateKeyMapsToConflictWithGenericMessage() {
        ResponseEntity<ErrorResponse> response = handler.handleDuplicateKey(
                new DuplicateKeyException("E11000 duplicate key error"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message())
                .isEqualTo("A record with the same unique value already exists");
        assertThat(response.getBody().message()).doesNotContain("E11000");
    }

    /**
     * Verifies that validation failures include field-level messages.
     */
    @Test
    void validationFailureMapsToBadRequestWithFieldErrors() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "userRegisterRequest");
        bindingResult.addError(new FieldError(
                "userRegisterRequest", "email", "Email must be a valid address"));

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(mock(MethodParameter.class), bindingResult);

        ResponseEntity<ErrorResponse> response =
                handler.handleValidationFailure(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Validation failed");
        assertThat(response.getBody().fieldErrors())
                .containsEntry("email", "Email must be a valid address");
    }

    /**
     * Verifies that ownership violations become a 403 payload.
     */
    @Test
    void forbiddenOperationMapsToForbidden() {
        ResponseEntity<ErrorResponse> response = handler.handleForbiddenOperation(
                new ForbiddenOperationException("Holding does not belong to this user"), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(403);
        assertThat(response.getBody().message()).isEqualTo("Holding does not belong to this user");
    }

    /**
     * Verifies that malformed request bodies become a 400 payload.
     */
    @Test
    void unreadableMessageMapsToBadRequest() {
        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException("Malformed JSON");

        ResponseEntity<ErrorResponse> response =
                handler.handleUnreadableMessage(exception, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Request body is missing or malformed");
        assertThat(response.getBody().path()).isEqualTo("/users/u1");
    }
}
