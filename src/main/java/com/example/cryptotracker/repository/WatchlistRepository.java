package com.example.cryptotracker.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.Watchlist;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "watchlists" collection. It resolves
 * the single watchlist owned by a user.
 */
public interface WatchlistRepository extends MongoRepository<Watchlist, String> {

    /**
     * Finds the watchlist of a user.
     *
     * @param userId owner user id
     * @return the watchlist when present
     */
    Optional<Watchlist> findByUserId(String userId);

    /**
     * Checks whether a user already has a watchlist.
     *
     * @param userId owner user id
     * @return true when a watchlist exists
     */
    boolean existsByUserId(String userId);
}
