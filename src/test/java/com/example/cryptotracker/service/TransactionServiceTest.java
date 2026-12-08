package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.TransactionCreateRequest;
import com.example.cryptotracker.dto.response.TransactionResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Transaction;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.TransactionRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.impl.TransactionServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for TransactionServiceImpl. They verify reference validation,
 * normalization, fee defaults, gross value calculation and ownership rules.
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CoinRepository coinRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    /**
     * Verifies creation with normalized symbol and type.
     */
    @Test
    void createNormalizesSymbolAndType() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction saved = invocation.getArgument(0);
            saved.setId("t1");
            return saved;
        });

        TransactionResponse response = transactionService.create("u1", request(" btc ", "buy"));

        assertThat(response.id()).isEqualTo("t1");
        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.type()).isEqualTo("BUY");
    }

    /**
     * Verifies that a missing fee defaults to zero.
     */
    @Test
    void createDefaultsMissingFeeToZero() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.create(
                "u1", new TransactionCreateRequest(
                        "BTC", "BUY", new BigDecimal("1"), new BigDecimal("100"),
                        null, LocalDateTime.now().minusHours(1), null));

        assertThat(response.fee()).isEqualByComparingTo("0");
        assertThat(response.totalValue()).isEqualByComparingTo("100");
    }

    /**
     * Verifies gross value calculation including fees.
     */
    @Test
    void createCalculatesTotalValueWithFee() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.create("u1", request("BTC", "SELL"));

        assertThat(response.totalValue()).isEqualByComparingTo("22510");
    }

    /**
     * Verifies that missing users are rejected.
     */
    @Test
    void createRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> transactionService.create("missing", request("BTC", "BUY")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    /**
     * Verifies that unknown coins are rejected.
     */
    @Test
    void createRejectsUnknownCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> transactionService.create("u1", request("DOGE", "BUY")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");
    }

    /**
     * Verifies the newest-first ledger listing.
     */
    @Test
    void getByUserIdReturnsLedger() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findByUserIdOrderByTransactedAtDesc("u1"))
                .thenReturn(List.of(transaction("t1", "u1", "BTC")));

        assertThat(transactionService.getByUserId("u1"))
                .extracting(TransactionResponse::coinId)
                .containsExactly("BTC");
    }

    /**
     * Verifies per-coin ledger filtering.
     */
    @Test
    void getByCoinNormalizesSymbol() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findByUserIdAndCoinIdOrderByTransactedAtDesc("u1", "ETH"))
                .thenReturn(List.of(transaction("t2", "u1", "ETH")));

        assertThat(transactionService.getByCoin("u1", " eth "))
                .extracting(TransactionResponse::coinId)
                .containsExactly("ETH");
    }

    /**
     * Verifies retrieval of an owned transaction.
     */
    @Test
    void getByIdReturnsTransaction() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findById("t1"))
                .thenReturn(Optional.of(transaction("t1", "u1", "BTC")));

        assertThat(transactionService.getById("u1", "t1").id()).isEqualTo("t1");
    }

    /**
     * Verifies that another user's transaction is hidden on read.
     */
    @Test
    void getByIdRejectsForeignTransaction() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findById("t1"))
                .thenReturn(Optional.of(transaction("t1", "u2", "BTC")));

        assertThatThrownBy(() -> transactionService.getById("u1", "t1"))
                .isInstanceOf(ForbiddenOperationException.class);
    }

    /**
     * Verifies that a missing transaction is reported.
     */
    @Test
    void getByIdRejectsMissingTransaction() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.getById("u1", "missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Verifies deletion of an owned transaction.
     */
    @Test
    void deleteRemovesOwnedTransaction() {
        Transaction stored = transaction("t1", "u1", "BTC");
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findById("t1")).thenReturn(Optional.of(stored));

        transactionService.delete("u1", "t1");

        verify(transactionRepository).delete(stored);
    }

    /**
     * Verifies that another user's transaction cannot be deleted.
     */
    @Test
    void deleteRejectsForeignTransaction() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.findById("t1"))
                .thenReturn(Optional.of(transaction("t1", "u2", "BTC")));

        assertThatThrownBy(() -> transactionService.delete("u1", "t1"))
                .isInstanceOf(ForbiddenOperationException.class);

        verify(transactionRepository, never()).delete(any(Transaction.class));
    }

    /**
     * Verifies that a user's ledger is counted without loading documents.
     */
    @Test
    void countByUserIdReturnsRepositoryCount() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(transactionRepository.countByUserId("u1")).thenReturn(4L);

        assertThat(transactionService.countByUserId("u1")).isEqualTo(4L);

        verify(transactionRepository).countByUserId("u1");
        verify(transactionRepository, never()).findByUserIdOrderByTransactedAtDesc("u1");
    }

    /**
     * Verifies that counting a missing user's ledger is rejected.
     */
    @Test
    void countByUserIdRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> transactionService.countByUserId("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Builds a valid transaction request.
     *
     * @param coinId coin symbol
     * @param type   BUY or SELL
     * @return transaction request
     */
    private TransactionCreateRequest request(String coinId, String type) {
        return new TransactionCreateRequest(
                coinId,
                type,
                new BigDecimal("0.5"),
                new BigDecimal("45000"),
                new BigDecimal("10"),
                LocalDateTime.of(2026, 4, 1, 10, 30),
                "initial buy");
    }

    /**
     * Builds a transaction document.
     *
     * @param id     transaction id
     * @param userId owner user id
     * @param coinId coin symbol
     * @return transaction document
     */
    private Transaction transaction(String id, String userId, String coinId) {
        Transaction transaction = new Transaction(
                userId,
                coinId,
                "BUY",
                new BigDecimal("0.5"),
                new BigDecimal("45000"),
                new BigDecimal("10"),
                LocalDateTime.of(2026, 4, 1, 10, 30),
                null);
        transaction.setId(id);
        return transaction;
    }
}
