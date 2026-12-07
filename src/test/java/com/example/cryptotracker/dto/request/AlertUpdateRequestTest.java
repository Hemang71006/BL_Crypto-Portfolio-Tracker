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
 * Validation tests for alert updates. They verify threshold, condition and
 * activation-state requirements.
 */
class AlertUpdateRequestTest {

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
        assertThat(validator.validate(
                new AlertUpdateRequest(new BigDecimal("70000"), "ABOVE", true))).isEmpty();
    }

    /**
     * Verifies that a null target price is rejected.
     */
    @Test
    void nullTargetPriceIsRejected() {
        assertThat(violationPaths(
                new AlertUpdateRequest(null, "ABOVE", true))).contains("targetPrice");
    }

    /**
     * Verifies that a zero target price is rejected.
     */
    @Test
    void zeroTargetPriceIsRejected() {
        assertThat(violationPaths(
                new AlertUpdateRequest(BigDecimal.ZERO, "ABOVE", true))).contains("targetPrice");
    }

    /**
     * Verifies that an invalid condition is rejected.
     */
    @Test
    void invalidConditionIsRejected() {
        assertThat(violationPaths(
                new AlertUpdateRequest(new BigDecimal("70000"), "EQUAL", true))).contains("condition");
    }

    /**
     * Verifies that a missing activation flag is rejected.
     */
    @Test
    void nullActiveFlagIsRejected() {
        assertThat(violationPaths(
                new AlertUpdateRequest(new BigDecimal("70000"), "BELOW", null))).contains("active");
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(AlertUpdateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
