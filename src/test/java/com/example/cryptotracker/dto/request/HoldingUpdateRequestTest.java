package com.example.cryptotracker.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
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
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for holding updates. They confirm that corrected purchase
 * values still satisfy the same quantity, price and date rules as creation.
 */
class HoldingUpdateRequestTest {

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
        assertThat(validator.validate(validRequest())).isEmpty();
    }

    /**
     * Verifies that a missing coin id is rejected.
     */
    @Test
    void nullCoinIdIsRejected() {
        HoldingUpdateRequest request = new HoldingUpdateRequest(
                null, new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("coinId");
    }

    /**
     * Verifies that a zero quantity is rejected.
     */
    @Test
    void zeroQuantityIsRejected() {
        HoldingUpdateRequest request = new HoldingUpdateRequest(
                "BTC", BigDecimal.ZERO, new BigDecimal("45000"), LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("quantity");
    }

    /**
     * Verifies that a zero price is rejected.
     */
    @Test
    void zeroBuyPriceIsRejected() {
        HoldingUpdateRequest request = new HoldingUpdateRequest(
                "BTC", new BigDecimal("0.5"), BigDecimal.ZERO, LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("buyPrice");
    }

    /**
     * Verifies that a future buy date is rejected.
     */
    @Test
    void futureBuyDateIsRejected() {
        HoldingUpdateRequest request = new HoldingUpdateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.now().plusDays(1));

        assertThat(violationPaths(request)).contains("buyDate");
    }

    /**
     * Verifies the decimal precision limit.
     */
    @Test
    void excessiveFractionDigitsAreRejected() {
        HoldingUpdateRequest request = new HoldingUpdateRequest(
                "BTC",
                new BigDecimal("0.123456789"),
                new BigDecimal("45000"),
                LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("quantity");
    }

    /**
     * Builds a valid update request.
     *
     * @return valid request
     */
    private HoldingUpdateRequest validRequest() {
        return new HoldingUpdateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.of(2026, 2, 1));
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(HoldingUpdateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
