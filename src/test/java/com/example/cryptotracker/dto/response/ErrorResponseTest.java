package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the standardized error response DTO. They verify the exposed
 * fields, value equality and the JSON behavior that omits null optional fields
 * while retaining validation details when they are present.
 */
class ErrorResponseTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Verifies that all error values are exposed through accessors.
     */
    @Test
    void exposesAllFields() {
        LocalDateTime timestamp = LocalDateTime.of(2026, 12, 7, 10, 0);
        Map<String, String> fieldErrors = Map.of("email", "invalid");

        ErrorResponse response =
                new ErrorResponse(timestamp, 400, "Bad Request", "Validation failed", "/users", fieldErrors);

        assertThat(response.timestamp()).isEqualTo(timestamp);
        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error()).isEqualTo("Bad Request");
        assertThat(response.message()).isEqualTo("Validation failed");
        assertThat(response.path()).isEqualTo("/users");
        assertThat(response.fieldErrors()).containsEntry("email", "invalid");
    }

    /**
     * Verifies that records with identical values are equal.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        LocalDateTime timestamp = LocalDateTime.of(2026, 12, 7, 10, 0);
        ErrorResponse first = new ErrorResponse(timestamp, 404, "Not Found", "Missing", "/users/x", null);
        ErrorResponse second = new ErrorResponse(timestamp, 404, "Not Found", "Missing", "/users/x", null);

        assertThat(first).isEqualTo(second);
    }

    /**
     * Verifies that null optional fields are omitted from JSON.
     */
    @Test
    void nullFieldsAreOmittedFromJson() throws Exception {
        ErrorResponse response = new ErrorResponse(null, 400, "Bad Request", "Missing body", "/users", null);

        String json = objectMapper.writeValueAsString(response);

        assertThat(json).doesNotContain("timestamp");
        assertThat(json).doesNotContain("fieldErrors");
        assertThat(json).contains("\"status\":400");
    }

    /**
     * Verifies that field errors are serialized when present.
     */
    @Test
    void fieldErrorsAreIncludedWhenPresent() throws Exception {
        ErrorResponse response = new ErrorResponse(
                null, 400, "Bad Request", "Validation failed", "/users", Map.of("email", "invalid"));

        String json = objectMapper.writeValueAsString(response);

        assertThat(json).contains("\"fieldErrors\"");
        assertThat(json).contains("\"email\":\"invalid\"");
    }

    /**
     * Verifies that the DTO uses non-null JSON inclusion.
     */
    @Test
    void nonNullInclusionIsConfigured() {
        JsonInclude annotation = ErrorResponse.class.getAnnotation(JsonInclude.class);

        assertThat(annotation).isNotNull();
        assertThat(annotation.value()).isEqualTo(JsonInclude.Include.NON_NULL);
    }
}
