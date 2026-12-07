package com.example.cryptotracker.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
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
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for alert creation. They verify required fields, positive
 * thresholds and the ABOVE/BELOW condition contract.
 */
class AlertCreateRequestTest {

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
        assertThat(validator.validate(
                new AlertCreateRequest("BTC", new BigDecimal("70000"), "ABOVE"))).isEmpty();
    }

    /**
     * Verifies that a blank coin id is rejected.
     */
    @Test
    void blankCoinIdIsRejected() {
        assertThat(violationPaths(
                new AlertCreateRequest(" ", new BigDecimal("70000"), "ABOVE"))).contains("coinId");
    }

    /**
     * Verifies that a null target price is rejected.
     */
    @Test
    void nullTargetPriceIsRejected() {
        assertThat(violationPaths(
                new AlertCreateRequest("BTC", null, "ABOVE"))).contains("targetPrice");
    }

    /**
     * Verifies that a zero target price is rejected.
     */
    @Test
    void zeroTargetPriceIsRejected() {
        assertThat(violationPaths(
                new AlertCreateRequest("BTC", BigDecimal.ZERO, "ABOVE"))).contains("targetPrice");
    }

    /**
     * Verifies that an unknown condition is rejected.
     */
    @Test
    void invalidConditionIsRejected() {
        assertThat(violationPaths(
                new AlertCreateRequest("BTC", new BigDecimal("70000"), "CROSSES"))).contains("condition");
    }

    /**
     * Verifies that a blank condition is rejected.
     */
    @Test
    void blankConditionIsRejected() {
        assertThat(violationPaths(
                new AlertCreateRequest("BTC", new BigDecimal("70000"), " "))).contains("condition");
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(AlertCreateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
