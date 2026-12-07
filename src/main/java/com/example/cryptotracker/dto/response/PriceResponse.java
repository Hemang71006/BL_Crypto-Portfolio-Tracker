package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Public representation of the latest market price for a coin, including the
 * currency, data source and refresh timestamp.
 */
public record PriceResponse(
        String coinId,
        BigDecimal price,
        String currency,
        String source,
        LocalDateTime updatedAt) {
}
