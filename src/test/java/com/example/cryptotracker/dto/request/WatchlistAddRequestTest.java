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
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for adding a coin to a watchlist. They verify that the coin
 * reference is present and non-blank.
 */
class WatchlistAddRequestTest {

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
     * Verifies that a valid request has no violations.
     */
    @Test
    void validRequestHasNoViolations() {
        assertThat(validator.validate(new WatchlistAddRequest("BTC"))).isEmpty();
    }

    /**
     * Verifies that a blank coin id is rejected.
     */
    @Test
    void blankCoinIdIsRejected() {
        assertThat(violationPaths(new WatchlistAddRequest(" "))).contains("coinId");
    }

    /**
     * Verifies that a null coin id is rejected.
     */
    @Test
    void nullCoinIdIsRejected() {
        assertThat(violationPaths(new WatchlistAddRequest(null))).contains("coinId");
    }

    /**
     * Verifies that the record exposes the coin id.
     */
    @Test
    void exposesCoinId() {
        assertThat(new WatchlistAddRequest("ETH").coinId()).isEqualTo("ETH");
    }

    /**
     * Verifies that the record declares a single coin component.
     */
    @Test
    void declaresSingleComponent() {
        assertThat(WatchlistAddRequest.class.getRecordComponents()).hasSize(1);
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(WatchlistAddRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
