package com.example.cryptotracker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.CoinPrice;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "prices" collection. It exposes
 * lookups by coin symbol plus symbol-sorted retrieval for dashboards.
 */
public interface CoinPriceRepository extends MongoRepository<CoinPrice, String> {

    /**
     * Finds the latest price for a coin.
     *
     * @param coinId coin symbol
     * @return the price document when present
     */
    Optional<CoinPrice> findByCoinId(String coinId);

    /**
     * Checks whether a price has already been recorded for a coin.
     *
     * @param coinId coin symbol
     * @return true when a price exists
     */
    boolean existsByCoinId(String coinId);

    /**
     * Returns every price ordered by coin symbol.
     *
     * @return sorted price list
     */
    List<CoinPrice> findAllByOrderByCoinIdAsc();
}
