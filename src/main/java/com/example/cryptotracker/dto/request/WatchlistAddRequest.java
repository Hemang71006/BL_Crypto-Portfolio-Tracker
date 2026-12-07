package com.example.cryptotracker.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body for adding a coin to a user's watchlist. The coin must already
 * exist in the coin master.
 */
public record WatchlistAddRequest(

        @NotBlank(message = "Coin id is required")
        String coinId) {
}
