package com.example.cryptotracker.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.Holding;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "holdings" collection. It provides
 * CRUD operations and derived per-user queries used by the holdings and
 * portfolio features.
 */
public interface HoldingRepository extends MongoRepository<Holding, String> {

    /**
     * Returns all holdings for one user.
     *
     * @param userId owner user id
     * @return matching holdings
     */
    List<Holding> findByUserId(String userId);

    /**
     * Returns holdings for a user ordered by newest purchase first.
     *
     * @param userId owner user id
     * @return sorted holdings
     */
    List<Holding> findByUserIdOrderByBuyDateDesc(String userId);
}
