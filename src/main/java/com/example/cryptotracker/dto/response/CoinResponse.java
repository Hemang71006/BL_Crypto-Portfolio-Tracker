package com.example.cryptotracker.dto.response;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Public representation of a supported cryptocurrency in the coin master
 * list. The id and symbol are both returned so clients can use either value
 * when referencing the coin in holdings or alerts.
 */
public record CoinResponse(
        String id,
        String name,
        String symbol,
        String category) {
}
