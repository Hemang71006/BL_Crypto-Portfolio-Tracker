package com.example.cryptotracker.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.Coin;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "coins" collection. It provides CRUD
 * operations plus derived queries for duplicate detection and symbol-sorted
 * retrieval of the supported coin master list.
 */
public interface CoinRepository extends MongoRepository<Coin, String> {

    /**
     * Checks whether a symbol is already present.
     *
     * @param symbol coin symbol
     * @return true when the symbol exists
     */
    boolean existsBySymbol(String symbol);

    /**
     * Returns every coin ordered by symbol.
     *
     * @return sorted coin list
     */
    List<Coin> findAllByOrderBySymbolAsc();
}
