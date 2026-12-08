package com.example.cryptotracker.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.Transaction;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "transactions" collection. It
 * exposes newest-first per-user and per-coin ledger queries.
 */
public interface TransactionRepository extends MongoRepository<Transaction, String> {

    /**
     * Returns a user's transactions newest first.
     *
     * @param userId owner user id
     * @return ledger entries
     */
    List<Transaction> findByUserIdOrderByTransactedAtDesc(String userId);

    /**
     * Returns a user's transactions for one coin newest first.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return ledger entries
     */
    List<Transaction> findByUserIdAndCoinIdOrderByTransactedAtDesc(String userId, String coinId);

    /**
     * Counts a user's ledger entries without loading their documents.
     *
     * @param userId owner user id
     * @return number of transactions
     */
    long countByUserId(String userId);
}
