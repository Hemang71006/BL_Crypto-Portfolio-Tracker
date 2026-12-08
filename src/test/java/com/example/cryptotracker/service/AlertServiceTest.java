package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.AlertCreateRequest;
import com.example.cryptotracker.dto.request.AlertUpdateRequest;
import com.example.cryptotracker.dto.response.AlertResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Alert;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.repository.AlertRepository;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.impl.AlertServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for AlertServiceImpl. They verify reference validation,
 * normalization, ownership rules and ABOVE/BELOW alert evaluation.
 */
@ExtendWith(MockitoExtension.class)
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private CoinRepository coinRepository;

    @Mock
    private CoinPriceRepository coinPriceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AlertServiceImpl alertService;

    /**
     * Verifies creation with normalized coin and condition.
     */
    @Test
    void createNormalizesCoinAndCondition() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> {
            Alert saved = invocation.getArgument(0);
            saved.setId("a1");
            return saved;
        });

        AlertResponse response = alertService.create(
                "u1", new AlertCreateRequest(" btc ", new BigDecimal("70000"), "above"));

        assertThat(response.id()).isEqualTo("a1");
        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.condition()).isEqualTo("ABOVE");
        assertThat(response.active()).isTrue();
    }

    /**
     * Verifies that alerts for missing users are rejected.
     */
    @Test
    void createRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> alertService.create(
                "missing", new AlertCreateRequest("BTC", new BigDecimal("70000"), "ABOVE")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");

        verify(alertRepository, never()).save(any(Alert.class));
    }

    /**
     * Verifies that alerts for unknown coins are rejected.
     */
    @Test
    void createRejectsUnknownCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> alertService.create(
                "u1", new AlertCreateRequest("DOGE", new BigDecimal("1"), "BELOW")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");
    }

    /**
     * Verifies that a non-existent ownership check fails.
     */
    @Test
    void updateRejectsMissingAlert() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertService.update("u1", "missing", updateRequest(true)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Verifies that updates apply every editable field.
     */
    @Test
    void updateChangesAlertFields() {
        Alert stored = alert("a1", "u1", "70000", "ABOVE", true);
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findById("a1")).thenReturn(Optional.of(stored));
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AlertResponse response = alertService.update("u1", "a1",
                new AlertUpdateRequest(new BigDecimal("65000"), "BELOW", false));

        assertThat(response.targetPrice()).isEqualByComparingTo("65000");
        assertThat(response.condition()).isEqualTo("BELOW");
        assertThat(response.active()).isFalse();
    }

    /**
     * Verifies that reactivating an alert clears its trigger time.
     */
    @Test
    void updateClearsTriggerWhenReactivated() {
        Alert stored = alert("a1", "u1", "70000", "ABOVE", false);
        stored.setTriggeredAt(LocalDateTime.now());
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findById("a1")).thenReturn(Optional.of(stored));
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AlertResponse response = alertService.update("u1", "a1", updateRequest(true));

        assertThat(response.active()).isTrue();
        assertThat(response.triggeredAt()).isNull();
    }

    /**
     * Verifies that another user's alert cannot be updated.
     */
    @Test
    void updateRejectsForeignAlert() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findById("a1"))
                .thenReturn(Optional.of(alert("a1", "u2", "70000", "ABOVE", true)));

        assertThatThrownBy(() -> alertService.update("u1", "a1", updateRequest(true)))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    /**
     * Verifies that an owned alert can be deleted.
     */
    @Test
    void deleteRemovesOwnedAlert() {
        Alert stored = alert("a1", "u1", "70000", "ABOVE", true);
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findById("a1")).thenReturn(Optional.of(stored));

        alertService.delete("u1", "a1");

        verify(alertRepository).delete(stored);
    }

    /**
     * Verifies that the per-user listing is mapped.
     */
    @Test
    void getByUserIdReturnsAlerts() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserId("u1"))
                .thenReturn(List.of(alert("a1", "u1", "70000", "ABOVE", true)));

        assertThat(alertService.getByUserId("u1"))
                .extracting(AlertResponse::coinId)
                .containsExactly("BTC");
    }

    /**
     * Verifies that an ABOVE alert triggers when the price reaches the target.
     */
    @Test
    void evaluateTriggersAboveAlert() {
        Alert stored = alert("a1", "u1", "70000", "ABOVE", true);
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserIdAndActiveTrue("u1")).thenReturn(List.of(stored));
        when(coinPriceRepository.findByCoinIdIn(List.of("BTC")))
                .thenReturn(List.of(price("BTC", "71000")));
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<AlertResponse> triggered = alertService.evaluate("u1");

        assertThat(triggered).hasSize(1);
        assertThat(triggered.get(0).active()).isFalse();
        assertThat(triggered.get(0).triggeredAt()).isNotNull();
    }

    /**
     * Verifies that a BELOW alert triggers when the price falls to the target.
     */
    @Test
    void evaluateTriggersBelowAlert() {
        Alert stored = alert("a1", "u1", "2500", "BELOW", true);
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserIdAndActiveTrue("u1")).thenReturn(List.of(stored));
        when(coinPriceRepository.findByCoinIdIn(List.of("BTC")))
                .thenReturn(List.of(price("BTC", "2400")));
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(alertService.evaluate("u1")).hasSize(1);
    }

    /**
     * Verifies that unmet conditions do not trigger.
     */
    @Test
    void evaluateIgnoresUnmetCondition() {
        Alert stored = alert("a1", "u1", "70000", "ABOVE", true);
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserIdAndActiveTrue("u1")).thenReturn(List.of(stored));
        when(coinPriceRepository.findByCoinIdIn(List.of("BTC")))
                .thenReturn(List.of(price("BTC", "69000")));

        assertThat(alertService.evaluate("u1")).isEmpty();
        verify(alertRepository, never()).save(any(Alert.class));
    }

    /**
     * Verifies that alerts without a recorded price are skipped.
     */
    @Test
    void evaluateSkipsCoinsWithoutPrice() {
        Alert stored = alert("a1", "u1", "70000", "ABOVE", true);
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserIdAndActiveTrue("u1")).thenReturn(List.of(stored));
        when(coinPriceRepository.findByCoinIdIn(List.of("BTC"))).thenReturn(List.of());

        assertThat(alertService.evaluate("u1")).isEmpty();
    }

    /**
     * Verifies that a user without active alerts evaluates to an empty list.
     */
    @Test
    void evaluateReturnsEmptyWhenNoActiveAlerts() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserIdAndActiveTrue("u1")).thenReturn(List.of());

        assertThat(alertService.evaluate("u1")).isEmpty();
    }

    /**
     * Verifies that evaluation loads prices only for the coins that have
     * active alerts instead of scanning the whole price collection.
     */
    @Test
    void evaluateLoadsPricesOnlyForAlertCoins() {
        Alert btc = alert("a1", "u1", "70000", "ABOVE", true);
        Alert eth = new Alert("u1", "ETH", new BigDecimal("3000"), "BELOW");
        eth.setId("a2");
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.findByUserIdAndActiveTrue("u1")).thenReturn(List.of(btc, eth));
        when(coinPriceRepository.findByCoinIdIn(List.of("BTC", "ETH")))
                .thenReturn(List.of(price("BTC", "71000"), price("ETH", "2900")));
        when(alertRepository.save(any(Alert.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(alertService.evaluate("u1")).hasSize(2);

        verify(coinPriceRepository).findByCoinIdIn(List.of("BTC", "ETH"));
        verify(coinPriceRepository, never()).findAllByOrderByCoinIdAsc();
    }

    /**
     * Verifies that active alerts are counted without loading each document.
     */
    @Test
    void countActiveByUserIdReturnsRepositoryCount() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(alertRepository.countByUserIdAndActiveTrue("u1")).thenReturn(3L);

        assertThat(alertService.countActiveByUserId("u1")).isEqualTo(3L);

        verify(alertRepository).countByUserIdAndActiveTrue("u1");
        verify(alertRepository, never()).findByUserId("u1");
    }

    /**
     * Verifies that counting alerts for a missing user is rejected.
     */
    @Test
    void countActiveByUserIdRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> alertService.countActiveByUserId("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Builds an update request.
     *
     * @param active activation state
     * @return update request
     */
    private AlertUpdateRequest updateRequest(boolean active) {
        return new AlertUpdateRequest(new BigDecimal("70000"), "ABOVE", active);
    }

    /**
     * Builds an alert document.
     *
     * @param id        alert id
     * @param userId    owner user id
     * @param target    target price
     * @param condition ABOVE or BELOW
     * @param active    activation state
     * @return alert document
     */
    private Alert alert(String id, String userId, String target, String condition, boolean active) {
        Alert alert = new Alert(userId, "BTC", new BigDecimal(target), condition);
        alert.setId(id);
        alert.setActive(active);
        return alert;
    }

    /**
     * Builds a price document.
     *
     * @param coinId coin symbol
     * @param price  market price
     * @return price document
     */
    private CoinPrice price(String coinId, String price) {
        return new CoinPrice(coinId, new BigDecimal(price), "USD", "MANUAL");
    }
}
