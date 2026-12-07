package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the aggregated portfolio position DTO. They verify exposed
 * fields, value semantics and the price-availability flag.
 */
class PortfolioHoldingResponseTest {

    /**
     * Verifies that every position field is exposed.
     */
    @Test
    void exposesAllFields() {
        PortfolioHoldingResponse response = response("BTC", "0.5", "22500", "32500", true);

        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.quantity()).isEqualByComparingTo("0.5");
        assertThat(response.investedAmount()).isEqualByComparingTo("22500");
        assertThat(response.currentValue()).isEqualByComparingTo("32500");
        assertThat(response.profitLoss()).isEqualByComparingTo("10000");
        assertThat(response.priceAvailable()).isTrue();
    }

    /**
     * Verifies equality for identical positions.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response("BTC", "0.5", "22500", "32500", true))
                .isEqualTo(response("BTC", "0.5", "22500", "32500", true));
    }

    /**
     * Verifies inequality when the price flag changes.
     */
    @Test
    void recordsWithDifferentPriceAvailabilityAreNotEqual() {
        assertThat(response("BTC", "0.5", "22500", "32500", true))
                .isNotEqualTo(response("BTC", "0.5", "22500", "32500", false));
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response("BTC", "0.5", "22500", "32500", true).hashCode())
                .isEqualTo(response("BTC", "0.5", "22500", "32500", true).hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(PortfolioHoldingResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder(
                "coinId", "quantity", "investedAmount", "currentValue", "profitLoss", "priceAvailable");
    }

    /**
     * Builds a portfolio position.
     *
     * @param coinId   coin symbol
     * @param quantity quantity
     * @param invested invested amount
     * @param value    current value
     * @param priced   whether a market price was available
     * @return response DTO
     */
    private PortfolioHoldingResponse response(
            String coinId, String quantity, String invested, String value, boolean priced) {
        BigDecimal investedAmount = new BigDecimal(invested);
        BigDecimal currentValue = new BigDecimal(value);
        return new PortfolioHoldingResponse(
                coinId,
                new BigDecimal(quantity),
                investedAmount,
                currentValue,
                currentValue.subtract(investedAmount),
                priced);
    }
}
