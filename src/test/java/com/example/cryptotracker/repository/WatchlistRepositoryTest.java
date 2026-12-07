package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.dao.DuplicateKeyException;

import com.example.cryptotracker.model.Watchlist;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for WatchlistRepository. They verify persistence,
 * lookup by user, existence checks, the unique user constraint and deletion.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class WatchlistRepositoryTest {

    @Autowired
    private WatchlistRepository watchlistRepository;

    /**
     * Cleans watchlists after each test.
     */
    @AfterEach
    void cleanUp() {
        watchlistRepository.deleteAll();
    }

    /**
     * Verifies persistence and generated ids.
     */
    @Test
    void savePersistsWatchlistAndGeneratesId() {
        Watchlist saved = watchlistRepository.save(watchlist("u1", List.of("BTC")));

        assertThat(saved.getId()).isNotBlank();
        assertThat(watchlistRepository.findById(saved.getId())).isPresent();
    }

    /**
     * Verifies lookup by user id.
     */
    @Test
    void findByUserIdReturnsWatchlist() {
        watchlistRepository.save(watchlist("u1", List.of("BTC", "ETH")));

        assertThat(watchlistRepository.findByUserId("u1"))
                .isPresent()
                .get()
                .extracting(Watchlist::getCoinIds)
                .isEqualTo(List.of("BTC", "ETH"));
    }

    /**
     * Verifies an empty result for a user without a watchlist.
     */
    @Test
    void findByUserIdReturnsEmptyForUnknownUser() {
        assertThat(watchlistRepository.findByUserId("unknown")).isEmpty();
    }

    /**
     * Verifies the existence check.
     */
    @Test
    void existsByUserIdReflectsStoredWatchlists() {
        assertThat(watchlistRepository.existsByUserId("u1")).isFalse();

        watchlistRepository.save(watchlist("u1", List.of("BTC")));

        assertThat(watchlistRepository.existsByUserId("u1")).isTrue();
    }

    /**
     * Verifies the unique user constraint.
     */
    @Test
    void duplicateWatchlistForUserIsRejected() {
        watchlistRepository.save(watchlist("u1", List.of("BTC")));

        assertThatThrownBy(() -> watchlistRepository.save(watchlist("u1", List.of("ETH"))))
                .isInstanceOf(DuplicateKeyException.class);
    }

    /**
     * Verifies deletion by id.
     */
    @Test
    void deleteByIdRemovesWatchlist() {
        Watchlist saved = watchlistRepository.save(watchlist("u1", List.of("SOL")));

        watchlistRepository.deleteById(saved.getId());

        assertThat(watchlistRepository.findById(saved.getId())).isEmpty();
    }

    /**
     * Builds a watchlist for repository tests.
     *
     * @param userId  owner user id
     * @param coinIds followed coins
     * @return watchlist document
     */
    private Watchlist watchlist(String userId, List<String> coinIds) {
        Watchlist watchlist = new Watchlist(userId);
        watchlist.setCoinIds(List.copyOf(coinIds));
        return watchlist;
    }
}
