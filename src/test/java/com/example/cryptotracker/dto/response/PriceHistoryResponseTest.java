package com.example.cryptotracker.dto.response;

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
 * Unit tests for the PriceHistoryResponse record. They verify that every field
 * is exposed unchanged and that record equality behaves as expected.
 */
class PriceHistoryResponseTest {

    private static final LocalDateTime RECORDED_AT = LocalDateTime.of(2026, 3, 1, 0, 0);

    /**
     * Verifies all accessors.
     */
    @Test
    void accessorsReturnConstructorValues() {
        PriceHistoryResponse response = new PriceHistoryResponse(
                "BTC", new BigDecimal("45500.75"), "USD", RECORDED_AT, "SEED");

        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.price()).isEqualByComparingTo("45500.75");
        assertThat(response.currency()).isEqualTo("USD");
        assertThat(response.recordedAt()).isEqualTo(RECORDED_AT);
        assertThat(response.source()).isEqualTo("SEED");
    }

    /**
     * Verifies that two equal records compare equal.
     */
    @Test
    void equalRecordsShareEquality() {
        PriceHistoryResponse first = new PriceHistoryResponse(
                "BTC", new BigDecimal("45500"), "USD", RECORDED_AT, "SEED");
        PriceHistoryResponse second = new PriceHistoryResponse(
                "BTC", new BigDecimal("45500"), "USD", RECORDED_AT, "SEED");

        assertThat(first).isEqualTo(second);
        assertThat(first).hasSameHashCodeAs(second);
    }

    /**
     * Verifies that a differing coin breaks equality.
     */
    @Test
    void differentCoinBreaksEquality() {
        PriceHistoryResponse first = new PriceHistoryResponse(
                "BTC", new BigDecimal("45500"), "USD", RECORDED_AT, "SEED");
        PriceHistoryResponse second = new PriceHistoryResponse(
                "ETH", new BigDecimal("45500"), "USD", RECORDED_AT, "SEED");

        assertThat(first).isNotEqualTo(second);
    }

    /**
     * Verifies that a differing price breaks equality.
     */
    @Test
    void differentPriceBreaksEquality() {
        PriceHistoryResponse first = new PriceHistoryResponse(
                "BTC", new BigDecimal("45500"), "USD", RECORDED_AT, "SEED");
        PriceHistoryResponse second = new PriceHistoryResponse(
                "BTC", new BigDecimal("46000"), "USD", RECORDED_AT, "SEED");

        assertThat(first).isNotEqualTo(second);
    }

    /**
     * Verifies that a null source is preserved.
     */
    @Test
    void nullSourceIsPreserved() {
        PriceHistoryResponse response = new PriceHistoryResponse(
                "BTC", new BigDecimal("45500"), "USD", RECORDED_AT, null);

        assertThat(response.source()).isNull();
    }
}
