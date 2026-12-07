package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Dashboard
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Consolidated snapshot of a user's activity. It combines portfolio value,
 * profit/loss, holding count, transaction count, active alerts, watchlist size
 * and the strongest priced position for a single dashboard view.
 */
public record DashboardResponse(
        String userId,
        BigDecimal portfolioValue,
        BigDecimal totalInvested,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage,
        int positionCount,
        int transactionCount,
        int activeAlertCount,
        int watchlistCount,
        String topPerformer,
        LocalDateTime generatedAt) {
}
