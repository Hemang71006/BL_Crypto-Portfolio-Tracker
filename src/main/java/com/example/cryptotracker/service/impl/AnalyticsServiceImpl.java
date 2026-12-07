package com.example.cryptotracker.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.response.CoinPerformanceResponse;
import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.dto.response.ProfitLossResponse;
import com.example.cryptotracker.service.AnalyticsService;
import com.example.cryptotracker.service.PortfolioService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of profit/loss analytics. It converts a portfolio valuation
 * into per-coin percentage returns and selects the best and worst performers,
 * considering only positions that have a market price.
 */
@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private static final int PERCENT_SCALE = 2;

    private final PortfolioService portfolioService;

    /**
     * Creates the service with its portfolio dependency.
     *
     * @param portfolioService portfolio valuation service
     */
    public AnalyticsServiceImpl(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    /**
     * Builds the profit/loss report for a user.
     *
     * @param userId owner user id
     * @return profit/loss report
     */
    @Override
    public ProfitLossResponse getProfitLossReport(String userId) {
        PortfolioResponse portfolio = portfolioService.getPortfolio(userId);

        List<CoinPerformanceResponse> positions = portfolio.holdings().stream()
                .map(this::toPerformance)
                .toList();

        List<CoinPerformanceResponse> priced = positions.stream()
                .filter(CoinPerformanceResponse::priceAvailable)
                .toList();

        CoinPerformanceResponse best = priced.stream()
                .max(Comparator.comparing(CoinPerformanceResponse::profitLossPercentage))
                .orElse(null);

        CoinPerformanceResponse worst = priced.stream()
                .min(Comparator.comparing(CoinPerformanceResponse::profitLossPercentage))
                .orElse(null);

        return new ProfitLossResponse(
                portfolio.userId(),
                portfolio.totalInvested(),
                portfolio.currentValue(),
                portfolio.profitLoss(),
                portfolio.profitLossPercentage(),
                best,
                worst,
                positions);
    }

    /**
     * Converts one aggregated position into a performance record.
     *
     * @param holding aggregated portfolio position
     * @return coin performance
     */
    private CoinPerformanceResponse toPerformance(PortfolioHoldingResponse holding) {
        BigDecimal percentage = holding.investedAmount().signum() == 0
                ? BigDecimal.ZERO.setScale(PERCENT_SCALE, RoundingMode.HALF_UP)
                : holding.profitLoss()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(holding.investedAmount(), PERCENT_SCALE, RoundingMode.HALF_UP);

        return new CoinPerformanceResponse(
                holding.coinId(),
                holding.quantity(),
                holding.investedAmount(),
                holding.currentValue(),
                holding.profitLoss(),
                percentage,
                holding.priceAvailable());
    }
}
