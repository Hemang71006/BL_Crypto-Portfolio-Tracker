package com.example.cryptotracker.service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;

import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.response.DashboardResponse;
import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.service.AlertService;
import com.example.cryptotracker.service.DashboardService;
import com.example.cryptotracker.service.PortfolioService;
import com.example.cryptotracker.service.TransactionService;
import com.example.cryptotracker.service.WatchlistService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Dashboard
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the dashboard service. It reuses the portfolio,
 * transaction, alert and watchlist services so the dashboard stays consistent
 * with each feature's own business rules.
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private final PortfolioService portfolioService;
    private final TransactionService transactionService;
    private final AlertService alertService;
    private final WatchlistService watchlistService;

    /**
     * Creates the service with its feature service dependencies.
     *
     * @param portfolioService   portfolio valuation service
     * @param transactionService transaction ledger service
     * @param alertService       price alert service
     * @param watchlistService   watchlist service
     */
    public DashboardServiceImpl(
            PortfolioService portfolioService,
            TransactionService transactionService,
            AlertService alertService,
            WatchlistService watchlistService) {
        this.portfolioService = portfolioService;
        this.transactionService = transactionService;
        this.alertService = alertService;
        this.watchlistService = watchlistService;
    }

    /**
     * Builds the consolidated dashboard snapshot.
     *
     * @param userId owner user id
     * @return consolidated dashboard
     */
    @Override
    public DashboardResponse getDashboard(String userId) {
        PortfolioResponse portfolio = portfolioService.getPortfolio(userId);

        // Counts are computed inside MongoDB instead of loading every document.
        int transactionCount = (int) transactionService.countByUserId(userId);
        int activeAlertCount = (int) alertService.countActiveByUserId(userId);
        int watchlistCount = watchlistService.countCoins(userId);

        String topPerformer = portfolio.holdings().stream()
                .filter(PortfolioHoldingResponse::priceAvailable)
                .max(Comparator.comparing(PortfolioHoldingResponse::profitLoss))
                .map(PortfolioHoldingResponse::coinId)
                .orElse(null);

        return new DashboardResponse(
                userId,
                portfolio.currentValue(),
                portfolio.totalInvested(),
                portfolio.profitLoss(),
                portfolio.profitLossPercentage(),
                portfolio.holdings().size(),
                transactionCount,
                activeAlertCount,
                watchlistCount,
                topPerformer,
                LocalDateTime.now());
    }
}
