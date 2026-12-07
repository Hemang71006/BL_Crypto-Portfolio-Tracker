package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the per-coin performance DTO. They verify exposed fields,
 * percentage reporting, price availability and record semantics.
 */
class CoinPerformanceResponseTest {

    /**
     * Verifies that every performance field is exposed.
     */
    @Test
    void exposesAllFields() {
        CoinPerformanceResponse response = response("BTC", "50.00", true);

        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.quantity()).isEqualByComparingTo("1");
        assertThat(response.investedAmount()).isEqualByComparingTo("100");
        assertThat(response.currentValue()).isEqualByComparingTo("150");
        assertThat(response.profitLoss()).isEqualByComparingTo("50");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("50.00");
        assertThat(response.priceAvailable()).isTrue();
    }

    /**
     * Verifies equality for identical performances.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response("BTC", "50.00", true)).isEqualTo(response("BTC", "50.00", true));
    }

    /**
     * Verifies inequality when the percentage changes.
     */
    @Test
    void recordsWithDifferentPercentagesAreNotEqual() {
        assertThat(response("BTC", "50.00", true)).isNotEqualTo(response("BTC", "-10.00", true));
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response("BTC", "50.00", true).hashCode())
                .isEqualTo(response("BTC", "50.00", true).hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(CoinPerformanceResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder(
                "coinId", "quantity", "investedAmount", "currentValue", "profitLoss",
                "profitLossPercentage", "priceAvailable");
    }

    /**
     * Builds a performance record with a 100 invested / 150 valued position.
     *
     * @param coinId     coin symbol
     * @param percentage profit/loss percentage
     * @param priced     whether a market price was available
     * @return response DTO
     */
    private CoinPerformanceResponse response(String coinId, String percentage, boolean priced) {
        return new CoinPerformanceResponse(
                coinId,
                BigDecimal.ONE,
                new BigDecimal("100"),
                new BigDecimal("150"),
                new BigDecimal("50"),
                new BigDecimal(percentage),
                priced);
    }
}
