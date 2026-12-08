package com.example.cryptotracker.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.TransactionCreateRequest;
import com.example.cryptotracker.dto.response.TransactionResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Transaction;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.TransactionRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.TransactionService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the transaction ledger. It validates user and coin
 * references, normalizes symbols and transaction types, calculates the gross
 * value including fees, and enforces ownership on reads and deletes.
 */
@Service
public class TransactionServiceImpl implements TransactionService {

    private static final int MONEY_SCALE = 8;

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CoinRepository coinRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param transactionRepository MongoDB transaction repository
     * @param userRepository        MongoDB user repository
     * @param coinRepository        MongoDB coin repository
     */
    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            CoinRepository coinRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.coinRepository = coinRepository;
    }

    /**
     * Records a transaction after validating its references.
     *
     * @param userId  owner user id
     * @param request validated transaction request
     * @return the recorded transaction
     */
    @Override
    public TransactionResponse create(String userId, TransactionCreateRequest request) {
        requireUser(userId);
        String coinId = normalizeCoinId(request.coinId());
        requireCoin(coinId);

        Transaction transaction = new Transaction(
                userId,
                coinId,
                normalizeType(request.type()),
                request.quantity(),
                request.price(),
                request.fee() == null ? BigDecimal.ZERO : request.fee(),
                request.transactedAt(),
                normalizeNotes(request.notes()));

        return mapToResponse(transactionRepository.save(transaction));
    }

    /**
     * Returns a user's ledger newest first.
     *
     * @param userId owner user id
     * @return ledger entries
     */
    @Override
    public List<TransactionResponse> getByUserId(String userId) {
        requireUser(userId);
        return transactionRepository.findByUserIdOrderByTransactedAtDesc(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Returns a user's ledger for one coin newest first.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return ledger entries
     */
    @Override
    public List<TransactionResponse> getByCoin(String userId, String coinId) {
        requireUser(userId);
        String symbol = normalizeCoinId(coinId);
        return transactionRepository
                .findByUserIdAndCoinIdOrderByTransactedAtDesc(userId, symbol)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Returns one owned transaction.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     * @return the matching transaction
     */
    @Override
    public TransactionResponse getById(String userId, String transactionId) {
        requireUser(userId);
        return mapToResponse(findOwnedTransaction(userId, transactionId));
    }

    /**
     * Deletes one owned transaction.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     */
    @Override
    public void delete(String userId, String transactionId) {
        requireUser(userId);
        transactionRepository.delete(findOwnedTransaction(userId, transactionId));
    }

    /**
     * Counts a user's ledger entries without loading them.
     *
     * @param userId owner user id
     * @return number of transactions
     */
    @Override
    public long countByUserId(String userId) {
        requireUser(userId);
        return transactionRepository.countByUserId(userId);
    }

    /**
     * Loads a transaction and confirms ownership.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     * @return the owned transaction
     */
    private Transaction findOwnedTransaction(String userId, String transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found with id '" + transactionId + "'"));

        if (!userId.equals(transaction.getUserId())) {
            throw new ForbiddenOperationException(
                    "Transaction '" + transactionId + "' does not belong to user '" + userId + "'");
        }

        return transaction;
    }

    /**
     * Ensures the user exists.
     *
     * @param userId owner user id
     */
    private void requireUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id '" + userId + "'");
        }
    }

    /**
     * Ensures the coin exists.
     *
     * @param coinId coin symbol
     */
    private void requireCoin(String coinId) {
        if (!coinRepository.existsById(coinId)) {
            throw new ResourceNotFoundException("Coin not found with id '" + coinId + "'");
        }
    }

    /**
     * Normalizes coin symbols.
     *
     * @param coinId raw coin symbol
     * @return upper-case symbol
     */
    private String normalizeCoinId(String coinId) {
        return coinId.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Normalizes the transaction direction.
     *
     * @param type raw type
     * @return upper-case type
     */
    private String normalizeType(String type) {
        return type.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Trims optional notes.
     *
     * @param notes raw notes
     * @return trimmed notes or null when absent
     */
    private String normalizeNotes(String notes) {
        if (notes == null || notes.isBlank()) {
            return null;
        }
        return notes.trim();
    }

    /**
     * Converts a transaction document into its API representation.
     *
     * @param transaction persisted transaction
     * @return response DTO
     */
    private TransactionResponse mapToResponse(Transaction transaction) {
        BigDecimal totalValue = transaction.getQuantity()
                .multiply(transaction.getPrice())
                .add(transaction.getFee())
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new TransactionResponse(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getCoinId(),
                transaction.getType(),
                transaction.getQuantity(),
                transaction.getPrice(),
                transaction.getFee(),
                totalValue,
                transaction.getTransactedAt(),
                transaction.getNotes());
    }
}
