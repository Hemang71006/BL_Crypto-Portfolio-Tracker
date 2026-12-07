package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the price response DTO. They verify exposed fields, record
 * value semantics and the stable API contract.
 */
class PriceResponseTest {

    private static final LocalDateTime UPDATED_AT = LocalDateTime.of(2026, 4, 1, 12, 0);

    /**
     * Verifies that every price field is exposed.
     */
    @Test
    void exposesAllFields() {
        PriceResponse response = response("BTC", "65000", "USD");

        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.price()).isEqualByComparingTo("65000");
        assertThat(response.currency()).isEqualTo("USD");
        assertThat(response.source()).isEqualTo("MANUAL");
        assertThat(response.updatedAt()).isEqualTo(UPDATED_AT);
    }

    /**
     * Verifies equality for identical values.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response("BTC", "65000", "USD")).isEqualTo(response("BTC", "65000", "USD"));
    }

    /**
     * Verifies inequality when the price changes.
     */
    @Test
    void recordsWithDifferentPricesAreNotEqual() {
        assertThat(response("BTC", "65000", "USD")).isNotEqualTo(response("BTC", "66000", "USD"));
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response("BTC", "65000", "USD").hashCode())
                .isEqualTo(response("BTC", "65000", "USD").hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(PriceResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components)
                .containsExactlyInAnyOrder("coinId", "price", "currency", "source", "updatedAt");
    }

    /**
     * Builds a price response.
     *
     * @param coinId   coin symbol
     * @param price    price value
     * @param currency currency code
     * @return response DTO
     */
    private PriceResponse response(String coinId, String price, String currency) {
        return new PriceResponse(coinId, new BigDecimal(price), currency, "MANUAL", UPDATED_AT);
    }
}
