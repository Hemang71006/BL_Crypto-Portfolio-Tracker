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
 * API representation of one historical price sample. It mirrors the stored
 * document without exposing the internal MongoDB identifier.
 */
public record PriceHistoryResponse(
        String coinId,
        BigDecimal price,
        String currency,
        LocalDateTime recordedAt,
        String source) {
}
