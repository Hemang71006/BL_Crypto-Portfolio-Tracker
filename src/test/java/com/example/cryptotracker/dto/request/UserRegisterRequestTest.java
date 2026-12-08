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
 * Validation tests for the user registration request DTO. They verify the
 * required name, email format, password length and maximum field sizes before
 * a request reaches the service layer.
 */
class UserRegisterRequestTest {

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
     * Verifies that a valid registration request has no violations.
     */
    @Test
    void validRequestHasNoViolations() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "password123");

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Verifies that a blank name is rejected.
     */
    @Test
    void blankNameIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest(" ", "ravi@mail.com", "password123");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an invalid email address is rejected.
     */
    @Test
    void invalidEmailIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "not-an-email", "password123");

        assertThat(violationPaths(request)).contains("email");
    }

    /**
     * Verifies that a password shorter than eight characters is rejected.
     */
    @Test
    void shortPasswordIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "short");

        assertThat(violationPaths(request)).contains("password");
    }

    /**
     * Verifies that a name longer than the configured limit is rejected.
     */
    @Test
    void overlongNameIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("a".repeat(101), "ravi@mail.com", "password123");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an ASCII password of exactly 72 bytes is accepted.
     */
    @Test
    void passwordAtExact72AsciiBytesIsAccepted() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "a".repeat(72));

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Verifies that an ASCII password of 73 bytes is rejected.
     */
    @Test
    void passwordOver72AsciiBytesIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "a".repeat(73));

        assertThat(violationPaths(request)).contains("password");
    }

    /**
     * Verifies that 36 two-byte characters (exactly 72 bytes) are accepted.
     */
    @Test
    void multibytePasswordAtExact72BytesIsAccepted() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "é".repeat(36));

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Verifies that 37 two-byte characters (74 bytes) are rejected even though
     * the password is well under 72 Java characters.
     */
    @Test
    void multibytePasswordOver72BytesIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "é".repeat(37));

        assertThat(violationPaths(request)).contains("password");
    }

    /**
     * Verifies that a password below 72 characters but above 72 UTF-8 bytes is
     * rejected, which the old character-based limit failed to catch.
     */
    @Test
    void multibytePasswordUnder72CharactersButOver72BytesIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "é".repeat(40));

        assertThat(violationPaths(request)).contains("password");
    }

    /**
     * Verifies that four-byte supplementary characters are measured correctly.
     * Nineteen emoji occupy 76 UTF-8 bytes and must be rejected.
     */
    @Test
    void supplementaryCharacterPasswordOver72BytesIsRejected() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "😀".repeat(19));

        assertThat(violationPaths(request)).contains("password");
    }

    /**
     * Verifies that eighteen four-byte emoji (exactly 72 bytes) are accepted.
     */
    @Test
    void supplementaryCharacterPasswordAtExact72BytesIsAccepted() {
        UserRegisterRequest request =
                new UserRegisterRequest("Ravi", "ravi@mail.com", "😀".repeat(18));

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Extracts the violated property paths from a request.
     *
     * @param request request to validate
     * @return set of violated field names
     */
    private Set<String> violationPaths(UserRegisterRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
