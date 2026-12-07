package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.dao.DuplicateKeyException;

import com.example.cryptotracker.model.CoinPrice;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for CoinPriceRepository. They verify persistence,
 * derived lookups, symbol ordering and the unique coin index.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class CoinPriceRepositoryTest {

    @Autowired
    private CoinPriceRepository coinPriceRepository;

    /**
     * Cleans prices after each test.
     */
    @AfterEach
    void cleanUp() {
        coinPriceRepository.deleteAll();
    }

    /**
     * Verifies persistence with the coin symbol as id.
     */
    @Test
    void savePersistsPriceWithSymbolId() {
        CoinPrice saved = coinPriceRepository.save(
                new CoinPrice("BTC", new BigDecimal("65000"), "USD", "MANUAL"));

        assertThat(saved.getId()).isEqualTo("BTC");
        assertThat(coinPriceRepository.findById("BTC")).isPresent();
    }

    /**
     * Verifies the findByCoinId derived query.
     */
    @Test
    void findByCoinIdReturnsStoredPrice() {
        coinPriceRepository.save(new CoinPrice("ETH", new BigDecimal("3100"), "USD", "MANUAL"));

        assertThat(coinPriceRepository.findByCoinId("ETH"))
                .isPresent()
                .get()
                .extracting(CoinPrice::getPrice)
                .isEqualTo(new BigDecimal("3100"));
    }

    /**
     * Verifies the existsByCoinId derived query.
     */
    @Test
    void existsByCoinIdReflectsStoredPrices() {
        assertThat(coinPriceRepository.existsByCoinId("SOL")).isFalse();

        coinPriceRepository.save(new CoinPrice("SOL", new BigDecimal("150"), "USD", "MANUAL"));

        assertThat(coinPriceRepository.existsByCoinId("SOL")).isTrue();
    }

    /**
     * Verifies symbol-sorted retrieval.
     */
    @Test
    void findAllByOrderByCoinIdAscReturnsSortedPrices() {
        coinPriceRepository.save(new CoinPrice("SOL", new BigDecimal("150"), "USD", "MANUAL"));
        coinPriceRepository.save(new CoinPrice("ADA", new BigDecimal("0.6"), "USD", "MANUAL"));
        coinPriceRepository.save(new CoinPrice("BTC", new BigDecimal("65000"), "USD", "MANUAL"));

        List<CoinPrice> prices = coinPriceRepository.findAllByOrderByCoinIdAsc();

        assertThat(prices).extracting(CoinPrice::getCoinId).containsExactly("ADA", "BTC", "SOL");
    }

    /**
     * Verifies deletion by id.
     */
    @Test
    void deleteByIdRemovesPrice() {
        coinPriceRepository.save(new CoinPrice("XRP", new BigDecimal("0.5"), "USD", "MANUAL"));

        coinPriceRepository.deleteById("XRP");

        assertThat(coinPriceRepository.findById("XRP")).isEmpty();
    }

    /**
     * Verifies the unique coin constraint.
     */
    @Test
    void duplicateCoinPriceIsRejected() {
        coinPriceRepository.save(new CoinPrice("BTC", new BigDecimal("65000"), "USD", "MANUAL"));

        CoinPrice duplicate = new CoinPrice("BTC", new BigDecimal("66000"), "USD", "MANUAL");
        duplicate.setId("BTC-2");

        assertThatThrownBy(() -> coinPriceRepository.save(duplicate))
                .isInstanceOf(DuplicateKeyException.class);
    }
}
