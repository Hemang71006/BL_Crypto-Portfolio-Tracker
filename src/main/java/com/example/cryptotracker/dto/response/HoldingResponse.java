package com.example.cryptotracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Public representation of a holding. It exposes the user, coin, quantity,
 * buy price and buy date without leaking the internal MongoDB document.
 */
public record HoldingResponse(
        String id,
        String userId,
        String coinId,
        BigDecimal quantity,
        BigDecimal buyPrice,
        LocalDate buyDate) {
}
