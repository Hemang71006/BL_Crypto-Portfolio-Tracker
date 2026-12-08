package com.example.cryptotracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.request.CoinCreateRequest;
import com.example.cryptotracker.dto.request.CoinUpdateRequest;
import com.example.cryptotracker.dto.response.CoinResponse;
import com.example.cryptotracker.exception.ResourceInUseException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.CoinService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the coin master REST endpoints. They verify status codes,
 * response contracts, validation failures and missing-coin error handling.
 */
@WebMvcTest(CoinController.class)
class CoinControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CoinService coinService;

    /**
     * Verifies successful coin creation.
     */
    @Test
    void createReturnsCreatedCoin() throws Exception {
        when(coinService.create(any(CoinCreateRequest.class))).thenReturn(response("BTC", "Bitcoin"));

        mockMvc.perform(post("/coins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CoinCreateRequest("BTC", "Bitcoin", "Large Cap"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("BTC"))
                .andExpect(jsonPath("$.symbol").value("BTC"));
    }

    /**
     * Verifies that an invalid symbol is rejected.
     */
    @Test
    void createRejectsInvalidSymbol() throws Exception {
        mockMvc.perform(post("/coins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CoinCreateRequest("B-T-C", "Bitcoin", "Large Cap"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.symbol").exists());

        verify(coinService, never()).create(any(CoinCreateRequest.class));
    }

    /**
     * Verifies listing all coins.
     */
    @Test
    void getAllReturnsCoinList() throws Exception {
        when(coinService.getAll()).thenReturn(List.of(
                response("ADA", "Cardano"),
                response("BTC", "Bitcoin")));

        mockMvc.perform(get("/coins"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("ADA"))
                .andExpect(jsonPath("$[1].symbol").value("BTC"));
    }

    /**
     * Verifies fetching a coin by symbol.
     */
    @Test
    void getByIdReturnsCoin() throws Exception {
        when(coinService.getById("BTC")).thenReturn(response("BTC", "Bitcoin"));

        mockMvc.perform(get("/coins/BTC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bitcoin"));
    }

    /**
     * Verifies the standardized 404 response for a missing coin.
     */
    @Test
    void getByIdReturnsNotFoundForMissingCoin() throws Exception {
        when(coinService.getById("XRP"))
                .thenThrow(new ResourceNotFoundException("Coin not found with id 'XRP'"));

        mockMvc.perform(get("/coins/XRP"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Coin not found with id 'XRP'"));
    }

    /**
     * Verifies a successful update.
     */
    @Test
    void updateReturnsUpdatedCoin() throws Exception {
        when(coinService.update(eq("BTC"), any(CoinUpdateRequest.class)))
                .thenReturn(new CoinResponse("BTC", "Bitcoin Core", "BTC", "Store of Value"));

        mockMvc.perform(put("/coins/BTC")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CoinUpdateRequest("Bitcoin Core", "Store of Value"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bitcoin Core"));
    }

    /**
     * Verifies deletion returns 204.
     */
    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/coins/ADA"))
                .andExpect(status().isNoContent());

        verify(coinService).delete("ADA");
    }

    /**
     * Verifies that deleting a referenced coin returns the standardized 409
     * conflict response instead of silently removing it.
     */
    @Test
    void deleteReturnsConflictWhenCoinIsReferenced() throws Exception {
        org.mockito.Mockito.doThrow(new ResourceInUseException(
                "Coin 'BTC' cannot be deleted because it is referenced by holdings"))
                .when(coinService).delete("BTC");

        mockMvc.perform(delete("/coins/BTC"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Coin 'BTC' cannot be deleted because it is referenced by holdings"));
    }

    /**
     * Verifies that deleting a missing coin returns 404.
     */
    @Test
    void deleteReturnsNotFoundForMissingCoin() throws Exception {
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Coin not found with id 'XRP'"))
                .when(coinService).delete("XRP");

        mockMvc.perform(delete("/coins/XRP"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Coin not found with id 'XRP'"));
    }

    /**
     * Builds a coin response for tests.
     *
     * @param symbol coin symbol
     * @param name   coin name
     * @return response DTO
     */
    private CoinResponse response(String symbol, String name) {
        return new CoinResponse(symbol, name, symbol, "Layer 1");
    }
}
