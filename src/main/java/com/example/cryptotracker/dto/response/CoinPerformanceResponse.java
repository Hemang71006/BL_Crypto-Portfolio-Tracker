package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Performance of a single coin position, including its percentage return.
 * Percentage values are rounded to two decimal places for reporting.
 */
public record CoinPerformanceResponse(
        String coinId,
        BigDecimal quantity,
        BigDecimal investedAmount,
        BigDecimal currentValue,
        BigDecimal profitLoss,
        BigDecimal profitLossPercentage,
        boolean priceAvailable) {
}
