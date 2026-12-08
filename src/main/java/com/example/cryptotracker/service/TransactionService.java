package com.example.cryptotracker.service;

import java.util.List;

import com.example.cryptotracker.dto.request.TransactionCreateRequest;
import com.example.cryptotracker.dto.response.TransactionResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for recording and reading a user's buy/sell ledger. The
 * ledger is append-oriented: entries can be read or removed but not silently
 * rewritten.
 */
public interface TransactionService {

    /**
     * Records a ledger entry for a user.
     *
     * @param userId  owner user id
     * @param request validated transaction request
     * @return the recorded transaction
     */
    TransactionResponse create(String userId, TransactionCreateRequest request);

    /**
     * Returns a user's transactions newest first.
     *
     * @param userId owner user id
     * @return ledger entries
     */
    List<TransactionResponse> getByUserId(String userId);

    /**
     * Returns a user's transactions for one coin newest first.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return ledger entries
     */
    List<TransactionResponse> getByCoin(String userId, String coinId);

    /**
     * Returns one owned transaction.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     * @return the matching transaction
     */
    TransactionResponse getById(String userId, String transactionId);

    /**
     * Removes an owned transaction.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     */
    void delete(String userId, String transactionId);

    /**
     * Counts a user's ledger entries without loading them.
     *
     * @param userId owner user id
     * @return number of transactions
     */
    long countByUserId(String userId);
}
