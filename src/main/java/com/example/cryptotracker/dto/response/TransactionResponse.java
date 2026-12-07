package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Public representation of a ledger entry, including the executed quantity,
 * price, fee, direction and timestamp.
 */
public record TransactionResponse(
        String id,
        String userId,
        String coinId,
        String type,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal fee,
        BigDecimal totalValue,
        LocalDateTime transactedAt,
        String notes) {
}
