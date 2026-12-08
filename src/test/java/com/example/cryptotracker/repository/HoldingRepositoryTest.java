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
import com.example.cryptotracker.repository.projection.PortfolioPositionAggregate;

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
     * Verifies that the aggregation sums quantity and investment per coin.
     */
    @Test
    void aggregatePositionsGroupsMultiplePurchasesOfSameCoin() {
        holdingRepository.save(holding("u1", "BTC", "1", "100", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u1", "BTC", "2", "200", LocalDate.of(2026, 2, 1)));

        List<PortfolioPositionAggregate> positions =
                holdingRepository.aggregatePositionsByUserId("u1");

        assertThat(positions).hasSize(1);
        assertThat(positions.get(0).getCoinId()).isEqualTo("BTC");
        assertThat(positions.get(0).getQuantity()).isEqualByComparingTo("3");
        assertThat(positions.get(0).getInvested()).isEqualByComparingTo("500");
    }

    /**
     * Verifies that different coins remain separate aggregation groups.
     */
    @Test
    void aggregatePositionsReturnsOneGroupPerCoin() {
        holdingRepository.save(holding("u1", "BTC", "0.5", "45000", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u1", "ETH", "1", "1800", LocalDate.of(2026, 1, 2)));

        List<PortfolioPositionAggregate> positions =
                holdingRepository.aggregatePositionsByUserId("u1");

        assertThat(positions).hasSize(2);
        assertThat(positions).extracting(PortfolioPositionAggregate::getCoinId)
                .containsExactly("BTC", "ETH");
    }

    /**
     * Verifies that the match stage excludes other users before grouping.
     */
    @Test
    void aggregatePositionsFiltersByUserId() {
        holdingRepository.save(holding("u1", "BTC", "1", "100", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u2", "BTC", "5", "100", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u2", "ETH", "2", "50", LocalDate.of(2026, 1, 1)));

        List<PortfolioPositionAggregate> positions =
                holdingRepository.aggregatePositionsByUserId("u1");

        assertThat(positions).hasSize(1);
        assertThat(positions.get(0).getQuantity()).isEqualByComparingTo("1");
    }

    /**
     * Verifies that a user without holdings returns an empty projection.
     */
    @Test
    void aggregatePositionsReturnsEmptyForUnknownUser() {
        holdingRepository.save(holding("u1", "BTC", "1", "100", LocalDate.of(2026, 1, 1)));

        assertThat(holdingRepository.aggregatePositionsByUserId("missing")).isEmpty();
    }

    /**
     * Verifies that the project stage orders results by coin symbol.
     */
    @Test
    void aggregatePositionsOrdersByCoinId() {
        holdingRepository.save(holding("u1", "SOL", "2", "100", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u1", "ADA", "10", "0.5", LocalDate.of(2026, 1, 1)));
        holdingRepository.save(holding("u1", "BTC", "0.1", "40000", LocalDate.of(2026, 1, 1)));

        List<PortfolioPositionAggregate> positions =
                holdingRepository.aggregatePositionsByUserId("u1");

        assertThat(positions).extracting(PortfolioPositionAggregate::getCoinId)
                .containsExactly("ADA", "BTC", "SOL");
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


