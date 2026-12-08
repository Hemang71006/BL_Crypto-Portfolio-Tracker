package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import com.example.cryptotracker.model.Alert;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for AlertRepository. They verify persistence,
 * per-user queries, active-alert filtering and deletion.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class AlertRepositoryTest {

    @Autowired
    private AlertRepository alertRepository;

    /**
     * Cleans alerts after each test.
     */
    @AfterEach
    void cleanUp() {
        alertRepository.deleteAll();
    }

    /**
     * Verifies persistence and generated ids.
     */
    @Test
    void savePersistsAlertAndGeneratesId() {
        Alert saved = alertRepository.save(alert("u1", "BTC", "70000", "ABOVE", true));

        assertThat(saved.getId()).isNotBlank();
        assertThat(alertRepository.findById(saved.getId())).isPresent();
    }

    /**
     * Verifies the per-user derived query.
     */
    @Test
    void findByUserIdReturnsOnlyThatUsersAlerts() {
        alertRepository.save(alert("u1", "BTC", "70000", "ABOVE", true));
        alertRepository.save(alert("u2", "ETH", "2500", "BELOW", true));

        List<Alert> alerts = alertRepository.findByUserId("u1");

        assertThat(alerts).hasSize(1);
        assertThat(alerts.get(0).getCoinId()).isEqualTo("BTC");
    }

    /**
     * Verifies that inactive alerts are filtered out.
     */
    @Test
    void findByUserIdAndActiveTrueExcludesInactiveAlerts() {
        alertRepository.save(alert("u1", "BTC", "70000", "ABOVE", true));
        alertRepository.save(alert("u1", "ETH", "2500", "BELOW", false));

        List<Alert> alerts = alertRepository.findByUserIdAndActiveTrue("u1");

        assertThat(alerts).hasSize(1);
        assertThat(alerts.get(0).getCoinId()).isEqualTo("BTC");
    }

    /**
     * Verifies an empty result for users without alerts.
     */
    @Test
    void findByUserIdReturnsEmptyListWhenNoAlertsExist() {
        assertThat(alertRepository.findByUserId("unknown")).isEmpty();
    }

    /**
     * Verifies that only active alerts of the requested user are counted.
     */
    @Test
    void countByUserIdAndActiveTrueCountsOnlyActiveAlertsOfUser() {
        alertRepository.save(alert("u1", "BTC", "70000", "ABOVE", true));
        alertRepository.save(alert("u1", "ETH", "2500", "BELOW", true));
        alertRepository.save(alert("u1", "SOL", "200", "ABOVE", false));
        alertRepository.save(alert("u2", "ADA", "1", "BELOW", true));

        assertThat(alertRepository.countByUserIdAndActiveTrue("u1")).isEqualTo(2);
    }

    /**
     * Verifies deletion by id.
     */
    @Test
    void deleteByIdRemovesAlert() {
        Alert saved = alertRepository.save(alert("u1", "SOL", "200", "ABOVE", true));

        alertRepository.deleteById(saved.getId());

        assertThat(alertRepository.findById(saved.getId())).isEmpty();
    }

    /**
     * Builds an alert for repository tests.
     *
     * @param userId    owner user id
     * @param coinId    coin symbol
     * @param target    target price
     * @param condition ABOVE or BELOW
     * @param active    activation state
     * @return alert document
     */
    private Alert alert(String userId, String coinId, String target, String condition, boolean active) {
        Alert alert = new Alert(userId, coinId, new BigDecimal(target), condition);
        alert.setActive(active);
        return alert;
    }
}
