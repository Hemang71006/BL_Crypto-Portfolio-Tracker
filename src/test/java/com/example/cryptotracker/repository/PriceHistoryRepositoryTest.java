package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.dao.DuplicateKeyException;

import com.example.cryptotracker.model.PriceHistory;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for PriceHistoryRepository. They verify storage,
 * chronological ordering, inclusive ranges, per-coin counters and the unique
 * compound index that prevents duplicate samples.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class PriceHistoryRepositoryTest {

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    /**
     * Clears samples before each test so startup-seeded data cannot interfere.
     */
    @BeforeEach
    void cleanBeforeTest() {
        priceHistoryRepository.deleteAll();
    }

    /**
     * Cleans historical samples after each test.
     */
    @AfterEach
    void cleanUp() {
        priceHistoryRepository.deleteAll();
    }

    /**
     * Verifies that a sample is stored in the dedicated collection.
     */
    @Test
    void savePersistsHistoricalSample() {
        PriceHistory saved = priceHistoryRepository.save(sample("BTC", "2026-03-01T00:00:00", "45500"));

        assertThat(saved.getId()).isNotNull();
        assertThat(priceHistoryRepository.findById(saved.getId())).isPresent();
    }

    /**
     * Verifies newest-first ordering for a coin.
     */
    @Test
    void findByCoinIdReturnsNewestFirst() {
        priceHistoryRepository.save(sample("BTC", "2026-01-01T00:00:00", "42000"));
        priceHistoryRepository.save(sample("BTC", "2026-03-01T00:00:00", "45500"));
        priceHistoryRepository.save(sample("BTC", "2026-02-01T00:00:00", "43800"));
        priceHistoryRepository.save(sample("ETH", "2026-02-01T00:00:00", "2480"));

        List<PriceHistory> history =
                priceHistoryRepository.findByCoinIdOrderByRecordedAtDesc("BTC");

        assertThat(history).extracting(PriceHistory::getPrice)
                .containsExactly(
                        new BigDecimal("45500"),
                        new BigDecimal("43800"),
                        new BigDecimal("42000"));
    }

    /**
     * Verifies an inclusive timestamp window ordered oldest-first.
     */
    @Test
    void findByCoinIdAndRecordedAtBetweenReturnsInclusiveWindow() {
        priceHistoryRepository.save(sample("ETH", "2026-01-01T00:00:00", "2250"));
        priceHistoryRepository.save(sample("ETH", "2026-02-01T00:00:00", "2480"));
        priceHistoryRepository.save(sample("ETH", "2026-03-01T00:00:00", "2610"));

        List<PriceHistory> history = priceHistoryRepository
                .findByCoinIdAndRecordedAtGreaterThanEqualAndRecordedAtLessThanEqualOrderByRecordedAtAsc(
                        "ETH",
                        LocalDateTime.of(2026, 1, 1, 0, 0),
                        LocalDateTime.of(2026, 2, 1, 0, 0));

        assertThat(history).extracting(PriceHistory::getPrice)
                .containsExactly(new BigDecimal("2250"), new BigDecimal("2480"));
    }

    /**
     * Verifies the per-coin existence query.
     */
    @Test
    void existsByCoinIdReflectsStoredSamples() {
        assertThat(priceHistoryRepository.existsByCoinId("SOL")).isFalse();

        priceHistoryRepository.save(sample("SOL", "2026-01-01T00:00:00", "98.40"));

        assertThat(priceHistoryRepository.existsByCoinId("SOL")).isTrue();
    }

    /**
     * Verifies that counting is scoped to one coin.
     */
    @Test
    void countByCoinIdCountsOnlySelectedCoin() {
        priceHistoryRepository.save(sample("ADA", "2026-01-01T00:00:00", "0.52"));
        priceHistoryRepository.save(sample("ADA", "2026-02-01T00:00:00", "0.61"));
        priceHistoryRepository.save(sample("BTC", "2026-01-01T00:00:00", "42000"));

        assertThat(priceHistoryRepository.countByCoinId("ADA")).isEqualTo(2);
    }

    /**
     * Verifies that the compound index rejects a duplicate coin/timestamp pair.
     */
    @Test
    void duplicateCoinAndTimestampIsRejected() {
        priceHistoryRepository.save(sample("BTC", "2026-01-01T00:00:00", "42000"));

        PriceHistory duplicate = sample("BTC", "2026-01-01T00:00:00", "43000");

        assertThatThrownBy(() -> priceHistoryRepository.save(duplicate))
                .isInstanceOf(DuplicateKeyException.class);
    }

    /**
     * Verifies deletion by identifier.
     */
    @Test
    void deleteByIdRemovesSample() {
        PriceHistory saved = priceHistoryRepository.save(
                sample("XRP", "2026-01-01T00:00:00", "0.50"));

        priceHistoryRepository.deleteById(saved.getId());

        assertThat(priceHistoryRepository.findById(saved.getId())).isEmpty();
    }

    /**
     * Builds a historical sample for repository tests.
     *
     * @param coinId     coin symbol
     * @param recordedAt ISO timestamp
     * @param price      price text
     * @return historical sample
     */
    private PriceHistory sample(String coinId, String recordedAt, String price) {
        return new PriceHistory(
                coinId,
                new BigDecimal(price),
                "USD",
                LocalDateTime.parse(recordedAt),
                "TEST");
    }
}
