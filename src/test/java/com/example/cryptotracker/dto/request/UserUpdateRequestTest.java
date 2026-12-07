package com.example.cryptotracker.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for the user profile update request DTO. Both name and
 * email are required because PUT replaces the editable profile, and each field
 * respects the same format and length rules as registration.
 */
class UserUpdateRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    /**
     * Creates a reusable Bean Validation validator.
     */
    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    /**
     * Releases the validator factory after the test class finishes.
     */
    @AfterAll
    static void closeValidator() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    /**
     * Verifies that a valid update request has no violations.
     */
    @Test
    void validRequestHasNoViolations() {
        UserUpdateRequest request = new UserUpdateRequest("Ravi Kumar", "ravi@mail.com");

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Verifies that a blank name is rejected.
     */
    @Test
    void blankNameIsRejected() {
        UserUpdateRequest request = new UserUpdateRequest(" ", "ravi@mail.com");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that a null name is rejected.
     */
    @Test
    void nullNameIsRejected() {
        UserUpdateRequest request = new UserUpdateRequest(null, "ravi@mail.com");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an invalid email address is rejected.
     */
    @Test
    void invalidEmailIsRejected() {
        UserUpdateRequest request = new UserUpdateRequest("Ravi", "not-an-email");

        assertThat(violationPaths(request)).contains("email");
    }

    /**
     * Verifies that an overlong name is rejected.
     */
    @Test
    void overlongNameIsRejected() {
        UserUpdateRequest request = new UserUpdateRequest("a".repeat(101), "ravi@mail.com");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that a null email is rejected.
     */
    @Test
    void nullEmailIsRejected() {
        UserUpdateRequest request = new UserUpdateRequest("Ravi", null);

        assertThat(violationPaths(request)).contains("email");
    }

    /**
     * Extracts the violated property paths from a request.
     *
     * @param request request to validate
     * @return set of violated field names
     */
    private Set<String> violationPaths(UserUpdateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
