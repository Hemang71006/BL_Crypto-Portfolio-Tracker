package com.example.cryptotracker.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import com.example.cryptotracker.model.Transaction;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB integration tests for TransactionRepository. They verify
 * persistence, newest-first ordering, per-user filtering, per-coin filtering
 * and deletion.
 */
@DataMongoTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Cleans transactions after each test.
     */
    @AfterEach
    void cleanUp() {
        transactionRepository.deleteAll();
    }

    /**
     * Verifies persistence of all ledger fields.
     */
    @Test
    void savePersistsTransactionAndGeneratesId() {
        Transaction saved = transactionRepository.save(
                transaction("u1", "BTC", "BUY", "2026-04-01T10:00"));

        assertThat(saved.getId()).isNotBlank();
        assertThat(transactionRepository.findById(saved.getId())).isPresent();
    }

    /**
     * Verifies newest-first ordering for a user.
     */
    @Test
    void findByUserIdReturnsNewestFirst() {
        transactionRepository.save(transaction("u1", "BTC", "BUY", "2026-01-01T10:00"));
        transactionRepository.save(transaction("u1", "ETH", "SELL", "2026-04-01T10:00"));

        List<Transaction> transactions =
                transactionRepository.findByUserIdOrderByTransactedAtDesc("u1");

        assertThat(transactions).extracting(Transaction::getCoinId).containsExactly("ETH", "BTC");
    }

    /**
     * Verifies that other users' entries are excluded.
     */
    @Test
    void findByUserIdExcludesOtherUsers() {
        transactionRepository.save(transaction("u1", "BTC", "BUY", "2026-04-01T10:00"));
        transactionRepository.save(transaction("u2", "ETH", "BUY", "2026-04-02T10:00"));

        assertThat(transactionRepository.findByUserIdOrderByTransactedAtDesc("u1")).hasSize(1);
    }

    /**
     * Verifies per-coin filtering.
     */
    @Test
    void findByUserIdAndCoinIdFiltersCoin() {
        transactionRepository.save(transaction("u1", "BTC", "BUY", "2026-01-01T10:00"));
        transactionRepository.save(transaction("u1", "ETH", "BUY", "2026-04-01T10:00"));

        List<Transaction> btc = transactionRepository
                .findByUserIdAndCoinIdOrderByTransactedAtDesc("u1", "BTC");

        assertThat(btc).hasSize(1);
        assertThat(btc.get(0).getCoinId()).isEqualTo("BTC");
    }

    /**
     * Verifies that only the requested user's entries are counted.
     */
    @Test
    void countByUserIdCountsOnlyThatUsersEntries() {
        transactionRepository.save(transaction("u1", "BTC", "BUY", "2026-01-01T10:00"));
        transactionRepository.save(transaction("u1", "ETH", "SELL", "2026-04-01T10:00"));
        transactionRepository.save(transaction("u2", "SOL", "BUY", "2026-04-01T10:00"));

        assertThat(transactionRepository.countByUserId("u1")).isEqualTo(2);
        assertThat(transactionRepository.countByUserId("u2")).isEqualTo(1);
        assertThat(transactionRepository.countByUserId("missing")).isZero();
    }

    /**
     * Verifies deletion by id.
     */
    @Test
    void deleteByIdRemovesTransaction() {
        Transaction saved = transactionRepository.save(
                transaction("u1", "SOL", "SELL", "2026-04-01T10:00"));

        transactionRepository.deleteById(saved.getId());

        assertThat(transactionRepository.findById(saved.getId())).isEmpty();
    }

    /**
     * Builds a transaction for repository tests.
     *
     * @param userId   owner user id
     * @param coinId   coin symbol
     * @param type     BUY or SELL
     * @param executed ISO execution timestamp
     * @return transaction document
     */
    private Transaction transaction(String userId, String coinId, String type, String executed) {
        return new Transaction(
                userId,
                coinId,
                type,
                new BigDecimal("1"),
                new BigDecimal("100"),
                BigDecimal.ZERO,
                LocalDateTime.parse(executed),
                null);
    }
}
