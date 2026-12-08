package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the PriceHistory document. They verify construction, accessors
 * and mutation of every persisted field.
 */
class PriceHistoryTest {

    private static final LocalDateTime RECORDED_AT = LocalDateTime.of(2026, 3, 1, 0, 0);

    /**
     * Verifies that the convenience constructor populates every field.
     */
    @Test
    void constructorPopulatesAllFields() {
        PriceHistory history = new PriceHistory(
                "BTC", new BigDecimal("45500.75"), "USD", RECORDED_AT, "SEED");

        assertThat(history.getCoinId()).isEqualTo("BTC");
        assertThat(history.getPrice()).isEqualByComparingTo("45500.75");
        assertThat(history.getCurrency()).isEqualTo("USD");
        assertThat(history.getRecordedAt()).isEqualTo(RECORDED_AT);
        assertThat(history.getSource()).isEqualTo("SEED");
    }

    /**
     * Verifies that the default constructor supports framework materialization.
     */
    @Test
    void defaultConstructorCreatesEmptyDocument() {
        PriceHistory history = new PriceHistory();

        assertThat(history.getId()).isNull();
        assertThat(history.getCoinId()).isNull();
        assertThat(history.getPrice()).isNull();
    }

    /**
     * Verifies identifier assignment.
     */
    @Test
    void idCanBeAssigned() {
        PriceHistory history = new PriceHistory();

        history.setId("history-1");

        assertThat(history.getId()).isEqualTo("history-1");
    }

    /**
     * Verifies that the price can be mutated.
     */
    @Test
    void priceCanBeUpdated() {
        PriceHistory history = new PriceHistory();

        history.setPrice(new BigDecimal("46000.25"));

        assertThat(history.getPrice()).isEqualByComparingTo("46000.25");
    }

    /**
     * Verifies that the timestamp can be mutated.
     */
    @Test
    void recordedAtCanBeUpdated() {
        PriceHistory history = new PriceHistory();

        history.setRecordedAt(RECORDED_AT);

        assertThat(history.getRecordedAt()).isEqualTo(RECORDED_AT);
    }

    /**
     * Verifies that coin, currency and source can be mutated.
     */
    @Test
    void descriptiveFieldsCanBeUpdated() {
        PriceHistory history = new PriceHistory();

        history.setCoinId("ETH");
        history.setCurrency("EUR");
        history.setSource("IMPORT");

        assertThat(history.getCoinId()).isEqualTo("ETH");
        assertThat(history.getCurrency()).isEqualTo("EUR");
        assertThat(history.getSource()).isEqualTo("IMPORT");
    }
}
