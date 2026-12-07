package com.example.cryptotracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.request.TransactionCreateRequest;
import com.example.cryptotracker.dto.response.TransactionResponse;
import com.example.cryptotracker.service.TransactionService;

import jakarta.validation.Valid;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller for the user transaction ledger. It supports recording buy
 * and sell entries, newest-first listing, per-coin filtering and removal.
 */
@RestController
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Creates the controller with its transaction service dependency.
     *
     * @param transactionService transaction ledger service
     */
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Records a transaction for a user.
     *
     * @param userId  owner user id
     * @param request validated transaction request
     * @return the recorded transaction with HTTP 201
     */
    @PostMapping("/users/{userId}/transactions")
    public ResponseEntity<TransactionResponse> create(
            @PathVariable String userId,
            @Valid @RequestBody TransactionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.create(userId, request));
    }

    /**
     * Returns a user's ledger newest first.
     *
     * @param userId owner user id
     * @return ledger entries
     */
    @GetMapping("/users/{userId}/transactions")
    public ResponseEntity<List<TransactionResponse>> getByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(transactionService.getByUserId(userId));
    }

    /**
     * Returns a user's ledger for one coin.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return ledger entries
     */
    @GetMapping("/users/{userId}/transactions/coin/{coinId}")
    public ResponseEntity<List<TransactionResponse>> getByCoin(
            @PathVariable String userId,
            @PathVariable String coinId) {
        return ResponseEntity.ok(transactionService.getByCoin(userId, coinId));
    }

    /**
     * Returns one transaction of a user.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     * @return the matching transaction
     */
    @GetMapping("/users/{userId}/transactions/{transactionId}")
    public ResponseEntity<TransactionResponse> getById(
            @PathVariable String userId,
            @PathVariable String transactionId) {
        return ResponseEntity.ok(transactionService.getById(userId, transactionId));
    }

    /**
     * Deletes one transaction of a user.
     *
     * @param userId        owner user id
     * @param transactionId transaction document id
     */
    @DeleteMapping("/users/{userId}/transactions/{transactionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String userId, @PathVariable String transactionId) {
        transactionService.delete(userId, transactionId);
    }
}
