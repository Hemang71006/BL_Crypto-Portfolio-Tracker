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
 * Validation tests for the coin creation request. They verify symbol format,
 * required fields and maximum lengths before the service writes to MongoDB.
 */
class CoinCreateRequestTest {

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
     * Verifies that a valid coin request has no violations.
     */
    @Test
    void validRequestHasNoViolations() {
        CoinCreateRequest request = new CoinCreateRequest("BTC", "Bitcoin", "Large Cap");

        assertThat(validator.validate(request)).isEmpty();
    }

    /**
     * Verifies that a blank symbol is rejected.
     */
    @Test
    void blankSymbolIsRejected() {
        CoinCreateRequest request = new CoinCreateRequest(" ", "Bitcoin", "Large Cap");

        assertThat(violationPaths(request)).contains("symbol");
    }

    /**
     * Verifies that an invalid symbol format is rejected.
     */
    @Test
    void invalidSymbolIsRejected() {
        CoinCreateRequest request = new CoinCreateRequest("B-T-C", "Bitcoin", "Large Cap");

        assertThat(violationPaths(request)).contains("symbol");
    }

    /**
     * Verifies that a blank name is rejected.
     */
    @Test
    void blankNameIsRejected() {
        CoinCreateRequest request = new CoinCreateRequest("BTC", " ", "Large Cap");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an overlong name is rejected.
     */
    @Test
    void overlongNameIsRejected() {
        CoinCreateRequest request =
                new CoinCreateRequest("BTC", "a".repeat(101), "Large Cap");

        assertThat(violationPaths(request)).contains("name");
    }

    /**
     * Verifies that an overlong category is rejected.
     */
    @Test
    void overlongCategoryIsRejected() {
        CoinCreateRequest request =
                new CoinCreateRequest("BTC", "Bitcoin", "a".repeat(51));

        assertThat(violationPaths(request)).contains("category");
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(CoinCreateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
