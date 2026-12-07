package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Profit and loss report for a user. It highlights the best and worst priced
 * positions and includes the complete per-coin performance breakdown.
 */
public record ProfitLossResponse(
        String userId,
        BigDecimal totalInvested,
        BigDecimal currentValue,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage,
        CoinPerformanceResponse bestPerformer,
        CoinPerformanceResponse worstPerformer,
        List<CoinPerformanceResponse> positions) {
}
