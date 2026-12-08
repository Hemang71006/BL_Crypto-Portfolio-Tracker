package com.example.cryptotracker.service;

import com.example.cryptotracker.dto.request.WatchlistAddRequest;
import com.example.cryptotracker.dto.response.WatchlistResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for a user's watchlist. The watchlist is created lazily on
 * first use and tracks coins the user wants to follow.
 */
public interface WatchlistService {

    /**
     * Returns the user's watchlist, creating an empty one when absent.
     *
     * @param userId owner user id
     * @return the watchlist
     */
    WatchlistResponse getWatchlist(String userId);

    /**
     * Adds a supported coin to the watchlist.
     *
     * @param userId  owner user id
     * @param request validated add request
     * @return the updated watchlist
     */
    WatchlistResponse addCoin(String userId, WatchlistAddRequest request);

    /**
     * Removes a coin from the watchlist.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return the updated watchlist
     */
    WatchlistResponse removeCoin(String userId, String coinId);

    /**
     * Counts the coins on a user's watchlist without creating a watchlist
     * document when none exists yet.
     *
     * @param userId owner user id
     * @return number of watchlisted coins
     */
    int countCoins(String userId);
}
