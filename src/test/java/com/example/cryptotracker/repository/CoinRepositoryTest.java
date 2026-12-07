package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

import com.example.cryptotracker.model.Coin;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for CoinRepository. They run against an isolated
 * test database and verify CRUD behavior, derived queries, symbol sorting and
 * the unique symbol index.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class CoinRepositoryTest {

    @Autowired
    private CoinRepository coinRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * Cleans the coins collection after each test.
     */
    @AfterEach
    void cleanUp() {
        coinRepository.deleteAll();
    }

    /**
     * Verifies that a coin is persisted with its symbol as id.
     */
    @Test
    void savePersistsCoinWithSymbolId() {
        Coin saved = coinRepository.save(new Coin("BTC", "Bitcoin", "Large Cap"));

        assertThat(saved.getId()).isEqualTo("BTC");
        assertThat(coinRepository.findById("BTC")).isPresent();
    }

    /**
     * Verifies the existsBySymbol derived query.
     */
    @Test
    void existsBySymbolReturnsTrueForRegisteredCoin() {
        coinRepository.save(new Coin("ETH", "Ethereum", "Smart Contract"));

        assertThat(coinRepository.existsBySymbol("ETH")).isTrue();
    }

    /**
     * Verifies the existsBySymbol query for an unknown coin.
     */
    @Test
    void existsBySymbolReturnsFalseForUnknownCoin() {
        assertThat(coinRepository.existsBySymbol("SOL")).isFalse();
    }

    /**
     * Verifies symbol-sorted retrieval.
     */
    @Test
    void findAllByOrderBySymbolAscReturnsSortedCoins() {
        coinRepository.save(new Coin("SOL", "Solana", "Layer 1"));
        coinRepository.save(new Coin("ADA", "Cardano", "Layer 1"));
        coinRepository.save(new Coin("BTC", "Bitcoin", "Large Cap"));

        List<Coin> coins = coinRepository.findAllByOrderBySymbolAsc();

        assertThat(coins).extracting(Coin::getSymbol).containsExactly("ADA", "BTC", "SOL");
    }

    /**
     * Verifies deletion by id.
     */
    @Test
    void deleteByIdRemovesCoin() {
        coinRepository.save(new Coin("XRP", "Ripple", "Payments"));

        coinRepository.deleteById("XRP");

        assertThat(coinRepository.findById("XRP")).isEmpty();
    }

    /**
     * Verifies the unique symbol constraint.
     */
    @Test
    void duplicateSymbolIsRejectedByUniqueIndex() {
        // Match the index name generated from the @Indexed annotation.
        mongoTemplate.indexOps(Coin.class)
                .ensureIndex(new Index().on("symbol", Sort.Direction.ASC).unique().named("symbol"));

        coinRepository.save(new Coin("BTC", "Bitcoin", "Large Cap"));

        // A different document id with the same symbol must violate the index.
        Coin duplicate = new Coin();
        duplicate.setId("BTC2");
        duplicate.setSymbol("BTC");
        duplicate.setName("Bitcoin Cash");
        duplicate.setCategory("Large Cap");

        assertThatThrownBy(() -> coinRepository.save(duplicate))
                .isInstanceOf(DuplicateKeyException.class);
    }
}
