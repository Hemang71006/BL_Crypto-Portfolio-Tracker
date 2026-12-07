package com.example.cryptotracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.request.TransactionCreateRequest;
import com.example.cryptotracker.dto.response.TransactionResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the transaction ledger endpoints. They verify recording,
 * listing, per-coin lookup, deletion, validation and error handling.
 */
@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TransactionService transactionService;

    /**
     * Verifies successful transaction recording.
     */
    @Test
    void createReturnsCreatedTransaction() throws Exception {
        when(transactionService.create(eq("u1"), any(TransactionCreateRequest.class)))
                .thenReturn(response());

        mockMvc.perform(post("/users/u1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("t1"))
                .andExpect(jsonPath("$.type").value("BUY"));
    }

    /**
     * Verifies that an invalid transaction type is rejected.
     */
    @Test
    void createRejectsInvalidType() throws Exception {
        TransactionCreateRequest invalid = new TransactionCreateRequest(
                "BTC", "TRANSFER", new BigDecimal("1"), new BigDecimal("100"),
                BigDecimal.ZERO, LocalDateTime.now().minusHours(1), null);

        mockMvc.perform(post("/users/u1/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.type").exists());

        verify(transactionService, never()).create(any(), any());
    }

    /**
     * Verifies newest-first ledger listing.
     */
    @Test
    void getByUserIdReturnsLedger() throws Exception {
        when(transactionService.getByUserId("u1")).thenReturn(List.of(response()));

        mockMvc.perform(get("/users/u1/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("t1"))
                .andExpect(jsonPath("$[0].coinId").value("BTC"));
    }

    /**
     * Verifies per-coin ledger lookup.
     */
    @Test
    void getByCoinReturnsFilteredLedger() throws Exception {
        when(transactionService.getByCoin("u1", "BTC")).thenReturn(List.of(response()));

        mockMvc.perform(get("/users/u1/transactions/coin/BTC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].coinId").value("BTC"));
    }

    /**
     * Verifies lookup of a single transaction.
     */
    @Test
    void getByIdReturnsTransaction() throws Exception {
        when(transactionService.getById("u1", "t1")).thenReturn(response());

        mockMvc.perform(get("/users/u1/transactions/t1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalValue").value(22510));
    }

    /**
     * Verifies deletion returns 204.
     */
    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/users/u1/transactions/t1"))
                .andExpect(status().isNoContent());

        verify(transactionService).delete("u1", "t1");
    }

    /**
     * Verifies the 403 response for another user's transaction.
     */
    @Test
    void getByIdReturnsForbiddenForForeignTransaction() throws Exception {
        when(transactionService.getById("u1", "t1"))
                .thenThrow(new ForbiddenOperationException("Transaction does not belong to user 'u1'"));

        mockMvc.perform(get("/users/u1/transactions/t1"))
                .andExpect(status().isForbidden());
    }

    /**
     * Verifies the 404 response for a missing transaction.
     */
    @Test
    void deleteReturnsNotFoundForMissingTransaction() throws Exception {
        doThrow(new ResourceNotFoundException("Transaction not found with id 'missing'"))
                .when(transactionService).delete("u1", "missing");

        mockMvc.perform(delete("/users/u1/transactions/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Transaction not found with id 'missing'"));
    }

    /**
     * Builds a valid transaction request.
     *
     * @return transaction request
     */
    private TransactionCreateRequest request() {
        return new TransactionCreateRequest(
                "BTC",
                "BUY",
                new BigDecimal("0.5"),
                new BigDecimal("45000"),
                new BigDecimal("10"),
                LocalDateTime.of(2026, 4, 1, 10, 30),
                "initial buy");
    }

    /**
     * Builds a transaction response.
     *
     * @return response DTO
     */
    private TransactionResponse response() {
        return new TransactionResponse(
                "t1",
                "u1",
                "BTC",
                "BUY",
                new BigDecimal("0.5"),
                new BigDecimal("45000"),
                new BigDecimal("10"),
                new BigDecimal("22510"),
                LocalDateTime.of(2026, 4, 1, 10, 30),
                "initial buy");
    }
}
