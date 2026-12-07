package com.example.cryptotracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.request.WatchlistAddRequest;
import com.example.cryptotracker.dto.response.WatchlistResponse;
import com.example.cryptotracker.service.WatchlistService;

import jakarta.validation.Valid;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller for a user's watchlist. It supports reading the list, adding
 * a coin and removing a coin.
 */
@RestController
public class WatchlistController {

    private final WatchlistService watchlistService;

    /**
     * Creates the controller with its watchlist service dependency.
     *
     * @param watchlistService watchlist service
     */
    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    /**
     * Returns the user's watchlist.
     *
     * @param userId owner user id
     * @return the watchlist
     */
    @GetMapping("/users/{userId}/watchlist")
    public ResponseEntity<WatchlistResponse> getWatchlist(@PathVariable String userId) {
        return ResponseEntity.ok(watchlistService.getWatchlist(userId));
    }

    /**
     * Adds a coin to the watchlist.
     *
     * @param userId  owner user id
     * @param request validated add request
     * @return the updated watchlist
     */
    @PostMapping("/users/{userId}/watchlist")
    public ResponseEntity<WatchlistResponse> addCoin(
            @PathVariable String userId,
            @Valid @RequestBody WatchlistAddRequest request) {
        return ResponseEntity.ok(watchlistService.addCoin(userId, request));
    }

    /**
     * Removes a coin from the watchlist.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return the updated watchlist
     */
    @DeleteMapping("/users/{userId}/watchlist/{coinId}")
    public ResponseEntity<WatchlistResponse> removeCoin(
            @PathVariable String userId,
            @PathVariable String coinId) {
        return ResponseEntity.ok(watchlistService.removeCoin(userId, coinId));
    }
}
