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
 * Validation tests for holding creation. They verify required references,
 * positive quantity and price, and a buy date that is not in the future.
 */
class HoldingCreateRequestTest {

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
     * Verifies that a valid holding request has no violations.
     */
    @Test
    void validRequestHasNoViolations() {
        assertThat(validator.validate(validRequest())).isEmpty();
    }

    /**
     * Verifies that a blank coin id is rejected.
     */
    @Test
    void blankCoinIdIsRejected() {
        HoldingCreateRequest request = new HoldingCreateRequest(
                " ", new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("coinId");
    }

    /**
     * Verifies that a null quantity is rejected.
     */
    @Test
    void nullQuantityIsRejected() {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", null, new BigDecimal("45000"), LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("quantity");
    }

    /**
     * Verifies that zero quantity is rejected.
     */
    @Test
    void zeroQuantityIsRejected() {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", BigDecimal.ZERO, new BigDecimal("45000"), LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("quantity");
    }

    /**
     * Verifies that a negative buy price is rejected.
     */
    @Test
    void negativeBuyPriceIsRejected() {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("-1"), LocalDate.of(2026, 2, 1));

        assertThat(violationPaths(request)).contains("buyPrice");
    }

    /**
     * Verifies that a future buy date is rejected.
     */
    @Test
    void futureBuyDateIsRejected() {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.now().plusDays(1));

        assertThat(violationPaths(request)).contains("buyDate");
    }

    /**
     * Verifies that a missing buy date is rejected.
     */
    @Test
    void nullBuyDateIsRejected() {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), null);

        assertThat(violationPaths(request)).contains("buyDate");
    }

    /**
     * Builds a valid request.
     *
     * @return valid holding request
     */
    private HoldingCreateRequest validRequest() {
        return new HoldingCreateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.of(2026, 2, 1));
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(HoldingCreateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
