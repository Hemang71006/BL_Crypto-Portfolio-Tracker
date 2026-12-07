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
 * Unit tests for the portfolio valuation DTO. They verify totals, percentage
 * reporting, position exposure and record value semantics.
 */
class PortfolioResponseTest {

    /**
     * Verifies that every valuation field is exposed.
     */
    @Test
    void exposesAllFields() {
        PortfolioResponse response = response("u1", "22500", "32500", "44.44");

        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.totalInvested()).isEqualByComparingTo("22500");
        assertThat(response.currentValue()).isEqualByComparingTo("32500");
        assertThat(response.profitLoss()).isEqualByComparingTo("10000");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("44.44");
        assertThat(response.holdings()).hasSize(1);
    }

    /**
     * Verifies equality for identical valuations.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response("u1", "22500", "32500", "44.44"))
                .isEqualTo(response("u1", "22500", "32500", "44.44"));
    }

    /**
     * Verifies inequality when the current value changes.
     */
    @Test
    void recordsWithDifferentValuesAreNotEqual() {
        assertThat(response("u1", "22500", "32500", "44.44"))
                .isNotEqualTo(response("u1", "22500", "30000", "33.33"));
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response("u1", "22500", "32500", "44.44").hashCode())
                .isEqualTo(response("u1", "22500", "32500", "44.44").hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(PortfolioResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder(
                "userId", "totalInvested", "currentValue", "profitLoss",
                "profitLossPercentage", "holdings");
    }

    /**
     * Builds a portfolio valuation.
     *
     * @param userId     user id
     * @param invested   invested amount
     * @param value      current value
     * @param percentage profit/loss percentage
     * @return response DTO
     */
    private PortfolioResponse response(
            String userId, String invested, String value, String percentage) {
        BigDecimal investedAmount = new BigDecimal(invested);
        BigDecimal currentValue = new BigDecimal(value);
        return new PortfolioResponse(
                userId,
                investedAmount,
                currentValue,
                currentValue.subtract(investedAmount),
                new BigDecimal(percentage),
                List.of(new PortfolioHoldingResponse(
                        "BTC",
                        new BigDecimal("0.5"),
                        investedAmount,
                        currentValue,
                        currentValue.subtract(investedAmount),
                        true)));
    }
}
