package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.response.DashboardResponse;
import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.service.impl.DashboardServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Dashboard
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for DashboardServiceImpl. They verify that the dashboard reuses
 * the portfolio valuation yet obtains activity counts through count queries
 * instead of loading every transaction, alert and watchlist document.
 */
@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private PortfolioService portfolioService;

    @Mock
    private TransactionService transactionService;

    @Mock
    private AlertService alertService;

    @Mock
    private WatchlistService watchlistService;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    /**
     * Verifies that all dashboard fields are assembled from the portfolio and
     * the optimized count methods.
     */
    @Test
    void getDashboardCombinesPortfolioAndCounts() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                holding("BTC", "1", "100", "200", true),
                holding("ETH", "2", "100", "150", true)));
        when(transactionService.countByUserId("u1")).thenReturn(5L);
        when(alertService.countActiveByUserId("u1")).thenReturn(2L);
        when(watchlistService.countCoins("u1")).thenReturn(3);

        DashboardResponse response = dashboardService.getDashboard("u1");

        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.portfolioValue()).isEqualByComparingTo("350");
        assertThat(response.totalInvested()).isEqualByComparingTo("200");
        assertThat(response.profitLoss()).isEqualByComparingTo("150");
        assertThat(response.positionCount()).isEqualTo(2);
        assertThat(response.transactionCount()).isEqualTo(5);
        assertThat(response.activeAlertCount()).isEqualTo(2);
        assertThat(response.watchlistCount()).isEqualTo(3);
        assertThat(response.topPerformer()).isEqualTo("BTC");
        assertThat(response.generatedAt()).isNotNull();
    }

    /**
     * Verifies that the dashboard uses count queries rather than list queries.
     */
    @Test
    void getDashboardUsesCountQueries() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio());
        when(transactionService.countByUserId("u1")).thenReturn(0L);
        when(alertService.countActiveByUserId("u1")).thenReturn(0L);
        when(watchlistService.countCoins("u1")).thenReturn(0);

        dashboardService.getDashboard("u1");

        verify(transactionService).countByUserId("u1");
        verify(alertService).countActiveByUserId("u1");
        verify(watchlistService).countCoins("u1");
        verify(transactionService, never()).getByUserId("u1");
        verify(alertService, never()).getByUserId("u1");
        verify(watchlistService, never()).getWatchlist("u1");
    }

    /**
     * Verifies the empty-portfolio case.
     */
    @Test
    void getDashboardReturnsNullTopPerformerForEmptyPortfolio() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio());
        when(transactionService.countByUserId("u1")).thenReturn(0L);
        when(alertService.countActiveByUserId("u1")).thenReturn(0L);
        when(watchlistService.countCoins("u1")).thenReturn(0);

        DashboardResponse response = dashboardService.getDashboard("u1");

        assertThat(response.portfolioValue()).isEqualByComparingTo("0");
        assertThat(response.positionCount()).isZero();
        assertThat(response.topPerformer()).isNull();
    }

    /**
     * Verifies that positions without a market price are ignored when choosing
     * the top performer.
     */
    @Test
    void getDashboardIgnoresUnpricedPositionsForTopPerformer() {
        when(portfolioService.getPortfolio("u1")).thenReturn(portfolio(
                holding("DOGE", "100", "50", "50", false),
                holding("BTC", "1", "100", "110", true)));
        when(transactionService.countByUserId("u1")).thenReturn(1L);
        when(alertService.countActiveByUserId("u1")).thenReturn(0L);
        when(watchlistService.countCoins("u1")).thenReturn(0);

        DashboardResponse response = dashboardService.getDashboard("u1");

        assertThat(response.topPerformer()).isEqualTo("BTC");
    }

    /**
     * Builds a portfolio response with the supplied positions.
     *
     * @param holdings aggregated positions
     * @return portfolio response
     */
    private PortfolioResponse portfolio(PortfolioHoldingResponse... holdings) {
        BigDecimal invested = BigDecimal.ZERO;
        BigDecimal value = BigDecimal.ZERO;
        for (PortfolioHoldingResponse holding : holdings) {
            invested = invested.add(holding.investedAmount());
            value = value.add(holding.currentValue());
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
                List.of(holdings));
    }

    /**
     * Builds one aggregated position for tests.
     *
     * @param coinId         coin symbol
     * @param quantity       total quantity
     * @param investedAmount total invested amount
     * @param currentValue   current market value
     * @param priceAvailable whether a market price was available
     * @return portfolio position
     */
    private PortfolioHoldingResponse holding(
            String coinId,
            String quantity,
            String investedAmount,
            String currentValue,
            boolean priceAvailable) {
        BigDecimal invested = new BigDecimal(investedAmount);
        BigDecimal value = new BigDecimal(currentValue);
        return new PortfolioHoldingResponse(
                coinId,
                new BigDecimal(quantity),
                invested,
                value,
                value.subtract(invested),
                priceAvailable);
    }
}
