package com.example.cryptotracker.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.Alert;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "alerts" collection. It exposes
 * per-user queries and retrieval of active alerts for evaluation.
 */
public interface AlertRepository extends MongoRepository<Alert, String> {

    /**
     * Returns every alert owned by a user.
     *
     * @param userId owner user id
     * @return matching alerts
     */
    List<Alert> findByUserId(String userId);

    /**
     * Returns the active alerts of a user.
     *
     * @param userId owner user id
     * @return active alerts
     */
    List<Alert> findByUserIdAndActiveTrue(String userId);

    /**
     * Counts the active alerts of a user without loading their documents.
     *
     * @param userId owner user id
     * @return number of active alerts
     */
    long countByUserIdAndActiveTrue(String userId);
}
