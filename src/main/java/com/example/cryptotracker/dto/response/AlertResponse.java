package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Public representation of a price alert, including its threshold, condition,
 * activation state and trigger timestamp when it has fired.
 */
public record AlertResponse(
        String id,
        String userId,
        String coinId,
        BigDecimal targetPrice,
        String condition,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime triggeredAt) {
}
