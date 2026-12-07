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
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for coin updates. The symbol is immutable, so only the
 * display name and optional category are validated here.
 */
class CoinUpdateRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    /**
     * Creates a reusable validator.
     */
    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    /**
     * Releases validator resources.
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
        CoinUpdateRequest request = new CoinUpdateRequest("Bitcoin", "Large Cap");

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Verifies that a blank name is rejected.
     */
    @Test
    void blankNameIsRejected() {
        CoinUpdateRequest request = new CoinUpdateRequest(" ", "Large Cap");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that a null name is rejected.
     */
    @Test
    void nullNameIsRejected() {
        CoinUpdateRequest request = new CoinUpdateRequest(null, "Large Cap");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an overlong name is rejected.
     */
    @Test
    void overlongNameIsRejected() {
        CoinUpdateRequest request = new CoinUpdateRequest("a".repeat(101), "Large Cap");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an overlong category is rejected.
     */
    @Test
    void overlongCategoryIsRejected() {
        CoinUpdateRequest request = new CoinUpdateRequest("Bitcoin", "a".repeat(51));

        assertThat(violationPaths(request)).contains("category");
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(CoinUpdateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
