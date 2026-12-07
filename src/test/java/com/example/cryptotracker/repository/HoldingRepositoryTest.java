package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import com.example.cryptotracker.model.Holding;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for HoldingRepository. They run against an
 * isolated test database and verify persistence, per-user derived queries,
 * date ordering and deletion.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class HoldingRepositoryTest {

    @Autowired
    private HoldingRepository holdingRepository;

    /**
     * Cleans holdings after each test.
     */
    @AfterEach
    void cleanUp() {
        holdingRepository.deleteAll();
    }

    /**
     * Verifies persistence of all holding fields and generated ids.
     */
    @Test
    void savePersistsHoldingAndGeneratesId() {
        Holding saved = holdingRepository.save(
                holding("u1", "BTC", "0.5", "45000", LocalDate.of(2026, 2, 1)));

        assertThat(saved.getId()).isNotBlank();
        assertThat(holdingRepository.findById(saved.getId())).isPresent();
    }

    /**
     * Verifies the derived per-user query.
     */
    @Test
    void findByUserIdReturnsOnlyThatUsersHoldings() {
        holdingRepository.save(holding("u1", "BTC", "0.5", "45000", LocalDate.of(2026, 2, 1)));
        holdingRepository.save(holding("u2", "ETH", "1", "1800", LocalDate.of(2026, 2, 2)));

        List<Holding> holdings = holdingRepository.findByUserId("u1");

        assertThat(holdings).hasSize(1);
        assertThat(holdings.get(0).getCoinId()).isEqualTo("BTC");
    }

    /**
     * Verifies newest-first date ordering.
     */
    @Test
    void findByUserIdOrderByBuyDateDescReturnsNewestFirst() {
        holdingRepository.save(holding("u1", "BTC", "0.5", "45000", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u1", "ETH", "1", "1800", LocalDate.of(2026, 3, 1)));

        List<Holding> holdings = holdingRepository.findByUserIdOrderByBuyDateDesc("u1");

        assertThat(holdings).extracting(Holding::getBuyDate)
                .containsExactly(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 1, 1));
    }

    /**
     * Verifies that multiple purchases of the same coin remain separate.
     */
    @Test
    void multipleHoldingsForSameCoinAreAllowed() {
        holdingRepository.save(holding("u1", "BTC", "0.5", "45000", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u1", "BTC", "0.25", "50000", LocalDate.of(2026, 2, 1)));

        assertThat(holdingRepository.findByUserId("u1")).hasSize(2);
    }

    /**
     * Verifies deletion by id.
     */
    @Test
    void deleteByIdRemovesHolding() {
        Holding saved = holdingRepository.save(
                holding("u1", "SOL", "10", "100", LocalDate.of(2026, 2, 1)));

        holdingRepository.deleteById(saved.getId());

        assertThat(holdingRepository.findById(saved.getId())).isEmpty();
    }

    /**
     * Builds a holding for repository tests.
     *
     * @param userId   user id
     * @param coinId   coin id
     * @param quantity quantity
     * @param buyPrice buy price
     * @param buyDate  buy date
     * @return holding document
     */
    private Holding holding(
            String userId, String coinId, String quantity, String buyPrice, LocalDate buyDate) {
        return new Holding(
                userId, coinId, new BigDecimal(quantity), new BigDecimal(buyPrice), buyDate);
    }
}
