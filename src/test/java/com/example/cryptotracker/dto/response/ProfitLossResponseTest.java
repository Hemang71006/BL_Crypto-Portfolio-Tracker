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
 * Unit tests for the profit/loss report DTO. They verify totals, performer
 * highlights, position lists and record semantics.
 */
class ProfitLossResponseTest {

    /**
     * Verifies that every report field is exposed.
     */
    @Test
    void exposesAllFields() {
        ProfitLossResponse response = report();

        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.totalInvested()).isEqualByComparingTo("300");
        assertThat(response.currentValue()).isEqualByComparingTo("330");
        assertThat(response.profitLoss()).isEqualByComparingTo("30");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("10.00");
        assertThat(response.bestPerformer().coinId()).isEqualTo("BTC");
        assertThat(response.worstPerformer().coinId()).isEqualTo("ETH");
        assertThat(response.positions()).hasSize(2);
    }

    /**
     * Verifies equality for identical reports.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(report()).isEqualTo(report());
    }

    /**
     * Verifies inequality when the positions change.
     */
    @Test
    void recordsWithDifferentPositionsAreNotEqual() {
        ProfitLossResponse first = report();
        ProfitLossResponse second = new ProfitLossResponse(
                first.userId(),
                first.totalInvested(),
                first.currentValue(),
                first.profitLoss(),
                first.profitLossPercentage(),
                first.bestPerformer(),
                first.worstPerformer(),
                List.of());

        assertThat(first).isNotEqualTo(second);
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(report().hashCode()).isEqualTo(report().hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(ProfitLossResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder(
                "userId", "totalInvested", "currentValue", "profitLoss",
                "profitLossPercentage", "bestPerformer", "worstPerformer", "positions");
    }

    /**
     * Builds a deterministic profit/loss report.
     *
     * @return report DTO
     */
    private ProfitLossResponse report() {
        CoinPerformanceResponse best = performance("BTC", "50", "150", "50", true);
        CoinPerformanceResponse worst = performance("ETH", "200", "180", "-10", true);

        return new ProfitLossResponse(
                "u1",
                new BigDecimal("300"),
                new BigDecimal("330"),
                new BigDecimal("30"),
                new BigDecimal("10.00"),
                best,
                worst,
                List.of(best, worst));
    }

    /**
     * Builds one performance record.
     *
     * @param coinId   coin symbol
     * @param invested invested amount
     * @param value    current value
     * @param percent  percentage return
     * @param priced   whether a market price was available
     * @return performance DTO
     */
    private CoinPerformanceResponse performance(
            String coinId, String invested, String value, String percent, boolean priced) {
        BigDecimal investedAmount = new BigDecimal(invested);
        BigDecimal currentValue = new BigDecimal(value);
        return new CoinPerformanceResponse(
                coinId,
                BigDecimal.ONE,
                investedAmount,
                currentValue,
                currentValue.subtract(investedAmount),
                new BigDecimal(percent),
                priced);
    }
}
