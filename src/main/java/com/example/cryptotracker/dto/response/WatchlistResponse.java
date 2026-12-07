package com.example.cryptotracker.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Public representation of a user's watchlist, including the followed coin
 * symbols and the last update timestamp.
 */
public record WatchlistResponse(
        String id,
        String userId,
        List<String> coinIds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
