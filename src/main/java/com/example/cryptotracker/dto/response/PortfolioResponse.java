package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Complete valuation snapshot for a user's portfolio. It reports invested
 * capital, current market value, absolute and percentage profit or loss, and
 * the aggregated position for every held coin.
 */
public record PortfolioResponse(
        String userId,
        BigDecimal totalInvested,
        BigDecimal currentValue,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage,
        List<PortfolioHoldingResponse> holdings) {
}
