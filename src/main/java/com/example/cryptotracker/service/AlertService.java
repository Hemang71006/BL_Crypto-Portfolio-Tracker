package com.example.cryptotracker.service;

import java.util.List;

import com.example.cryptotracker.dto.request.AlertCreateRequest;
import com.example.cryptotracker.dto.request.AlertUpdateRequest;
import com.example.cryptotracker.dto.response.AlertResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for managing and evaluating user price alerts. Evaluation
 * compares active alerts against the latest recorded coin prices.
 */
public interface AlertService {

    /**
     * Creates an alert for a user.
     *
     * @param userId  owner user id
     * @param request validated alert request
     * @return the created alert
     */
    AlertResponse create(String userId, AlertCreateRequest request);

    /**
     * Returns every alert owned by a user.
     *
     * @param userId owner user id
     * @return alerts for the user
     */
    List<AlertResponse> getByUserId(String userId);

    /**
     * Updates an alert owned by a user.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     * @param request validated update request
     * @return the updated alert
     */
    AlertResponse update(String userId, String alertId, AlertUpdateRequest request);

    /**
     * Deletes an alert owned by a user.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     */
    void delete(String userId, String alertId);

    /**
     * Evaluates active alerts against the latest prices and deactivates the
     * alerts whose thresholds have been met.
     *
     * @param userId owner user id
     * @return alerts that triggered during this evaluation
     */
    List<AlertResponse> evaluate(String userId);

    /**
     * Counts the active alerts of a user without loading the alert documents.
     *
     * @param userId owner user id
     * @return number of active alerts
     */
    long countActiveByUserId(String userId);
}
