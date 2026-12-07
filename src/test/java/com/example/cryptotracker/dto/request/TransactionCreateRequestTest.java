package com.example.cryptotracker.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validation tests for transaction creation. They verify direction, positive
 * values, non-negative fees, past execution times and note limits.
 */
class TransactionCreateRequestTest {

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
        assertThat(validator.validate(validRequest())).isEmpty();
    }

    /**
     * Verifies that an invalid transaction type is rejected.
     */
    @Test
    void invalidTypeIsRejected() {
        TransactionCreateRequest request = new TransactionCreateRequest(
                "BTC", "TRANSFER", new BigDecimal("1"), new BigDecimal("100"),
                BigDecimal.ZERO, LocalDateTime.now(), null);

        assertThat(violationPaths(request)).contains("type");
    }

    /**
     * Verifies that a zero quantity is rejected.
     */
    @Test
    void zeroQuantityIsRejected() {
        TransactionCreateRequest request = new TransactionCreateRequest(
                "BTC", "BUY", BigDecimal.ZERO, new BigDecimal("100"),
                BigDecimal.ZERO, LocalDateTime.now(), null);

        assertThat(violationPaths(request)).contains("quantity");
    }

    /**
     * Verifies that a negative fee is rejected.
     */
    @Test
    void negativeFeeIsRejected() {
        TransactionCreateRequest request = new TransactionCreateRequest(
                "BTC", "BUY", new BigDecimal("1"), new BigDecimal("100"),
                new BigDecimal("-1"), LocalDateTime.now(), null);

        assertThat(violationPaths(request)).contains("fee");
    }

    /**
     * Verifies that a future execution time is rejected.
     */
    @Test
    void futureTimestampIsRejected() {
        TransactionCreateRequest request = new TransactionCreateRequest(
                "BTC", "SELL", new BigDecimal("1"), new BigDecimal("100"),
                BigDecimal.ZERO, LocalDateTime.now().plusDays(1), null);

        assertThat(violationPaths(request)).contains("transactedAt");
    }

    /**
     * Verifies that overlong notes are rejected.
     */
    @Test
    void overlongNotesAreRejected() {
        TransactionCreateRequest request = new TransactionCreateRequest(
                "BTC", "BUY", new BigDecimal("1"), new BigDecimal("100"),
                BigDecimal.ZERO, LocalDateTime.now(), "a".repeat(251));

        assertThat(violationPaths(request)).contains("notes");
    }

    /**
     * Builds a valid request.
     *
     * @return valid transaction request
     */
    private TransactionCreateRequest validRequest() {
        return new TransactionCreateRequest(
                "BTC", "BUY", new BigDecimal("0.5"), new BigDecimal("45000"),
                BigDecimal.ZERO, LocalDateTime.now().minusHours(1), "initial buy");
    }

    /**
     * Extracts violated field names.
     *
     * @param request request to validate
     * @return set of violated fields
     */
    private Set<String> violationPaths(TransactionCreateRequest request) {
        return validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
