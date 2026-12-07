package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Aggregated position for one coin inside a user's portfolio. Quantities and
 * invested amounts across multiple purchases are combined, while current value
 * uses the latest recorded market price when one is available.
 */
public record PortfolioHoldingResponse(
        String coinId,
        BigDecimal quantity,
        BigDecimal investedAmount,
        BigDecimal currentValue,
        BigDecimal profitLoss,
        boolean priceAvailable) {
}
