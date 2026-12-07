package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.response.CoinPerformanceResponse;
import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.dto.response.ProfitLossResponse;
import com.example.cryptotracker.service.impl.AnalyticsServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for AnalyticsServiceImpl. They verify percentage calculation,
 * best/worst performer selection, unpriced-position handling and report
 * totals.
 */
@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private PortfolioService portfolioService;

    @InjectMocks
    private AnalyticsServiceImpl analyticsService;

    /**
     * Verifies per-coin percentage calculation.
     */
    @Test
    void calculatesPercentageForEachPosition() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                position("BTC", "100", "150", true)));

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.positions()).hasSize(1);
        assertThat(report.positions().get(0).profitLossPercentage()).isEqualByComparingTo("50.00");
    }

    /**
     * Verifies the best and worst performer selection.
     */
    @Test
    void selectsBestAndWorstPerformers() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                position("BTC", "100", "150", true),
                position("ETH", "200", "180", true)));

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.bestPerformer()).isNotNull();
        assertThat(report.bestPerformer().coinId()).isEqualTo("BTC");
        assertThat(report.worstPerformer()).isNotNull();
        assertThat(report.worstPerformer().coinId()).isEqualTo("ETH");
    }

    /**
     * Verifies that unpriced positions are excluded from performer highlights.
     */
    @Test
    void ignoresUnpricedPositionsForHighlights() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                position("BTC", "100", "150", true),
                position("DOGE", "10", "10", false)));

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.bestPerformer().coinId()).isEqualTo("BTC");
        assertThat(report.worstPerformer().coinId()).isEqualTo("BTC");
        assertThat(report.positions()).hasSize(2);
    }

    /**
     * Verifies that an empty portfolio has no performers.
     */
    @Test
    void emptyPortfolioHasNoPerformers() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio());

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.positions()).isEmpty();
        assertThat(report.bestPerformer()).isNull();
        assertThat(report.worstPerformer()).isNull();
    }

    /**
     * Verifies that all-unpriced portfolios have no performers.
     */
    @Test
    void unpricedPortfolioHasNoPerformers() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                position("DOGE", "10", "10", false)));

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.bestPerformer()).isNull();
        assertThat(report.worstPerformer()).isNull();
    }

    /**
     * Verifies that totals are carried over from the portfolio valuation.
     */
    @Test
    void copiesPortfolioTotals() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                position("BTC", "100", "150", true)));

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.userId()).isEqualTo("u1");
        assertThat(report.totalInvested()).isEqualByComparingTo("100");
        assertThat(report.currentValue()).isEqualByComparingTo("150");
        assertThat(report.profitLossPercentage()).isEqualByComparingTo("50.00");
    }

    /**
     * Verifies that a zero invested amount yields a zero percentage.
     */
    @Test
    void zeroInvestedAmountYieldsZeroPercentage() {
        when(portfolioService.getPortfolio("u1")).thenReturn(new PortfolioResponse(
                "u1",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("0.00"),
                List.of(new PortfolioHoldingResponse(
                        "BTC", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO, true))));

        ProfitLossResponse report = analyticsService.getProfitLossReport("u1");

        assertThat(report.positions().get(0).profitLossPercentage())
                .isEqualByComparingTo("0.00");
    }

    /**
     * Builds a portfolio with the given positions.
     *
     * @param positions portfolio positions
     * @return portfolio response
     */
    private PortfolioResponse portfolio(PortfolioHoldingResponse... positions) {
        BigDecimal invested = BigDecimal.ZERO;
        BigDecimal value = BigDecimal.ZERO;
        for (PortfolioHoldingResponse position : positions) {
            invested = invested.add(position.investedAmount());
            value = value.add(position.currentValue());
        }
        BigDecimal profitLoss = value.subtract(invested);
        BigDecimal percentage = invested.signum() == 0
                ? new BigDecimal("0.00")
                : profitLoss.multiply(BigDecimal.valueOf(100))
                        .divide(invested, 2, java.math.RoundingMode.HALF_UP);

        return new PortfolioResponse(
                "u1",
                invested,
                value,
                profitLoss,
                percentage,
                List.of(positions));
    }

    /**
     * Builds a portfolio position.
     *
     * @param coinId   coin symbol
     * @param invested invested amount
     * @param value    current value
     * @param priced   whether a market price was available
     * @return position DTO
     */
    private PortfolioHoldingResponse position(
            String coinId, String invested, String value, boolean priced) {
        BigDecimal investedAmount = new BigDecimal(invested);
        BigDecimal currentValue = new BigDecimal(value);
        return new PortfolioHoldingResponse(
                coinId,
                BigDecimal.ONE,
                investedAmount,
                currentValue,
                currentValue.subtract(investedAmount),
                priced);
    }
}
