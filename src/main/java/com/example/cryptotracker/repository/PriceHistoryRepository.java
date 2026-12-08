package com.example.cryptotracker.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.example.cryptotracker.model.PriceHistory;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "price_history" collection. Queries
 * are backed by the compound coin/timestamp index so history lookups never
 * scan the whole collection.
 */
public interface PriceHistoryRepository extends MongoRepository<PriceHistory, String> {

    /**
     * Returns the newest samples first for a coin.
     *
     * @param coinId coin symbol
     * @return historical samples ordered from newest to oldest
     */
    List<PriceHistory> findByCoinIdOrderByRecordedAtDesc(String coinId);

    /**
     * Returns samples inside an inclusive time window in chronological order.
     *
     * @param coinId coin symbol
     * @param from   inclusive start instant
     * @param to     inclusive end instant
     * @return matching samples ordered from oldest to newest
     */
    @Query(
            value = "{ 'coinId': ?0, 'recordedAt': { $gte: ?1, $lte: ?2 } }",
            sort = "{ 'recordedAt': 1 }")
    List<PriceHistory> findByCoinIdAndRecordedAtGreaterThanEqualAndRecordedAtLessThanEqualOrderByRecordedAtAsc(
            String coinId,
            LocalDateTime from,
            LocalDateTime to);

    /**
     * Checks whether any historical sample exists for a coin.
     *
     * @param coinId coin symbol
     * @return true when at least one sample exists
     */
    boolean existsByCoinId(String coinId);

    /**
     * Counts the samples stored for a coin.
     *
     * @param coinId coin symbol
     * @return number of samples
     */
    long countByCoinId(String coinId);
}
