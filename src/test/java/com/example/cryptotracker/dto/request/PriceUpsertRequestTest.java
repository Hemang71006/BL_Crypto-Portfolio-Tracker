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
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for price upserts. They verify positive prices, valid
 * currency codes and the optional source length limit.
 */
class PriceUpsertRequestTest {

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
        assertThat(validator.validate(new PriceUpsertRequest(
                new BigDecimal("65000"), "USD", "MANUAL"))).isEmpty();
    }

    /**
     * Verifies that a null price is rejected.
     */
    @Test
    void nullPriceIsRejected() {
        assertThat(violationPaths(new PriceUpsertRequest(null, "USD", "MANUAL")))
                .contains("price");
    }

    /**
     * Verifies that a zero price is rejected.
     */
    @Test
    void zeroPriceIsRejected() {
        assertThat(violationPaths(new PriceUpsertRequest(BigDecimal.ZERO, "USD", "MANUAL")))
                .contains("price");
    }

    /**
     * Verifies that an invalid currency code is rejected.
     */
    @Test
    void invalidCurrencyIsRejected() {
        assertThat(violationPaths(new PriceUpsertRequest(new BigDecimal("65000"), "US", "MANUAL")))
                .contains("currency");
    }

    /**
     * Verifies that a blank currency is rejected.
     */
    @Test
    void blankCurrencyIsRejected() {
        assertThat(violationPaths(new PriceUpsertRequest(new BigDecimal("65000"), " ", "MANUAL")))
                .contains("currency");
    }

    /**
     * Verifies that an overlong source is rejected.
     */
    @Test
    void overlongSourceIsRejected() {
        assertThat(violationPaths(new PriceUpsertRequest(
                new BigDecimal("65000"), "USD", "a".repeat(51)))).contains("source");
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(PriceUpsertRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
