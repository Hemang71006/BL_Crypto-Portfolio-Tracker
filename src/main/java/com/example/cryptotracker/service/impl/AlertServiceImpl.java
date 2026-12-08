package com.example.cryptotracker.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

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
import com.example.cryptotracker.service.AlertService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of price alerts. Alerts are validated against the coin
 * master, owned by a single user, and evaluated against the latest recorded
 * market prices with ABOVE/BELOW conditions.
 */
@Service
public class AlertServiceImpl implements AlertService {

    private static final String ABOVE = "ABOVE";
    private static final String BELOW = "BELOW";

    private final AlertRepository alertRepository;
    private final CoinRepository coinRepository;
    private final CoinPriceRepository coinPriceRepository;
    private final UserRepository userRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param alertRepository     MongoDB alert repository
     * @param coinRepository      MongoDB coin repository
     * @param coinPriceRepository MongoDB price repository
     * @param userRepository      MongoDB user repository
     */
    public AlertServiceImpl(
            AlertRepository alertRepository,
            CoinRepository coinRepository,
            CoinPriceRepository coinPriceRepository,
            UserRepository userRepository) {
        this.alertRepository = alertRepository;
        this.coinRepository = coinRepository;
        this.coinPriceRepository = coinPriceRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates an alert for an existing user and coin.
     *
     * @param userId  owner user id
     * @param request validated alert request
     * @return the created alert
     */
    @Override
    public AlertResponse create(String userId, AlertCreateRequest request) {
        requireUser(userId);
        String coinId = normalizeCoinId(request.coinId());
        requireCoin(coinId);

        Alert alert = new Alert(
                userId,
                coinId,
                request.targetPrice(),
                normalizeCondition(request.condition()));

        return mapToResponse(alertRepository.save(alert));
    }

    /**
     * Returns every alert of a user.
     *
     * @param userId owner user id
     * @return alerts for the user
     */
    @Override
    public List<AlertResponse> getByUserId(String userId) {
        requireUser(userId);
        return alertRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Updates the editable fields of an owned alert.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     * @param request validated update request
     * @return the updated alert
     */
    @Override
    public AlertResponse update(String userId, String alertId, AlertUpdateRequest request) {
        requireUser(userId);
        Alert alert = findOwnedAlert(userId, alertId);

        alert.setTargetPrice(request.targetPrice());
        alert.setCondition(normalizeCondition(request.condition()));
        alert.setActive(request.active());

        if (request.active()) {
            // Reactivating an alert clears the previous trigger timestamp.
            alert.setTriggeredAt(null);
        }

        return mapToResponse(alertRepository.save(alert));
    }

    /**
     * Deletes an owned alert.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     */
    @Override
    public void delete(String userId, String alertId) {
        requireUser(userId);
        alertRepository.delete(findOwnedAlert(userId, alertId));
    }

    /**
     * Evaluates active alerts and deactivates the ones that fired.
     *
     * @param userId owner user id
     * @return triggered alerts
     */
    @Override
    public List<AlertResponse> evaluate(String userId) {
        requireUser(userId);

        List<Alert> activeAlerts = alertRepository.findByUserIdAndActiveTrue(userId);
        if (activeAlerts.isEmpty()) {
            return List.of();
        }

        // Fetch prices only for the coins that actually have active alerts.
        List<String> coinIds = activeAlerts.stream()
                .map(Alert::getCoinId)
                .distinct()
                .toList();

        Map<String, BigDecimal> prices = coinPriceRepository.findByCoinIdIn(coinIds).stream()
                .collect(Collectors.toMap(CoinPrice::getCoinId, CoinPrice::getPrice,
                        (first, second) -> second));

        List<AlertResponse> triggered = new ArrayList<>();
        for (Alert alert : activeAlerts) {
            BigDecimal price = prices.get(alert.getCoinId());
            if (price != null && matches(alert, price)) {
                alert.setActive(false);
                alert.setTriggeredAt(LocalDateTime.now());
                triggered.add(mapToResponse(alertRepository.save(alert)));
            }
        }

        return triggered;
    }

    /**
     * Counts active alerts without materializing their documents.
     *
     * @param userId owner user id
     * @return number of active alerts
     */
    @Override
    public long countActiveByUserId(String userId) {
        requireUser(userId);
        return alertRepository.countByUserIdAndActiveTrue(userId);
    }

    /**
     * Decides whether a price satisfies an alert condition.
     *
     * @param alert alert to test
     * @param price current market price
     * @return true when the threshold is met
     */
    private boolean matches(Alert alert, BigDecimal price) {
        int comparison = price.compareTo(alert.getTargetPrice());
        return ABOVE.equals(alert.getCondition()) ? comparison >= 0 : comparison <= 0;
    }

    /**
     * Loads an alert and confirms ownership.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     * @return the owned alert
     */
    private Alert findOwnedAlert(String userId, String alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Alert not found with id '" + alertId + "'"));

        if (!userId.equals(alert.getUserId())) {
            throw new ForbiddenOperationException(
                    "Alert '" + alertId + "' does not belong to user '" + userId + "'");
        }

        return alert;
    }

    /**
     * Ensures the user exists.
     *
     * @param userId owner user id
     */
    private void requireUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id '" + userId + "'");
        }
    }

    /**
     * Ensures the coin exists.
     *
     * @param coinId coin symbol
     */
    private void requireCoin(String coinId) {
        if (!coinRepository.existsById(coinId)) {
            throw new ResourceNotFoundException("Coin not found with id '" + coinId + "'");
        }
    }

    /**
     * Normalizes coin symbols for lookups and storage.
     *
     * @param coinId raw coin symbol
     * @return upper-case symbol
     */
    private String normalizeCoinId(String coinId) {
        return coinId.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Normalizes the alert condition.
     *
     * @param condition raw condition
     * @return upper-case condition
     */
    private String normalizeCondition(String condition) {
        return condition.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Converts an alert document into its API representation.
     *
     * @param alert persisted alert
     * @return response DTO
     */
    private AlertResponse mapToResponse(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getUserId(),
                alert.getCoinId(),
                alert.getTargetPrice(),
                alert.getCondition(),
                alert.isActive(),
                alert.getCreatedAt(),
                alert.getTriggeredAt());
    }
}
