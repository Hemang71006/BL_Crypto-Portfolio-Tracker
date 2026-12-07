package com.example.cryptotracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.PriceService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the price endpoints. They verify upsert behavior, response
 * contracts, validation failures and missing price/coin errors.
 */
@WebMvcTest(PriceController.class)
class PriceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private PriceService priceService;

    /**
     * Verifies a successful price upsert.
     */
    @Test
    void upsertReturnsStoredPrice() throws Exception {
        when(priceService.upsert(eq("BTC"), any(PriceUpsertRequest.class)))
                .thenReturn(response("BTC"));

        mockMvc.perform(put("/coins/BTC/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PriceUpsertRequest(new BigDecimal("65000"), "USD", "MANUAL"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinId").value("BTC"))
                .andExpect(jsonPath("$.price").value(65000));
    }

    /**
     * Verifies rejection of a non-positive price.
     */
    @Test
    void upsertRejectsZeroPrice() throws Exception {
        mockMvc.perform(put("/coins/BTC/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PriceUpsertRequest(BigDecimal.ZERO, "USD", "MANUAL"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.price").exists());

        verify(priceService, never()).upsert(any(), any());
    }

    /**
     * Verifies rejection of an invalid currency code.
     */
    @Test
    void upsertRejectsInvalidCurrency() throws Exception {
        mockMvc.perform(put("/coins/BTC/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PriceUpsertRequest(new BigDecimal("65000"), "US", "MANUAL"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.currency").exists());
    }

    /**
     * Verifies fetching a coin price.
     */
    @Test
    void getByCoinIdReturnsPrice() throws Exception {
        when(priceService.getByCoinId("BTC")).thenReturn(response("BTC"));

        mockMvc.perform(get("/coins/BTC/price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    /**
     * Verifies the 404 response for a missing price.
     */
    @Test
    void getByCoinIdReturnsNotFoundForMissingPrice() throws Exception {
        when(priceService.getByCoinId("SOL"))
                .thenThrow(new ResourceNotFoundException("Price not found for coin 'SOL'"));

        mockMvc.perform(get("/coins/SOL/price"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Price not found for coin 'SOL'"));
    }

    /**
     * Verifies listing all prices.
     */
    @Test
    void getAllReturnsPriceList() throws Exception {
        when(priceService.getAll()).thenReturn(List.of(response("ADA"), response("BTC")));

        mockMvc.perform(get("/prices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].coinId").value("ADA"))
                .andExpect(jsonPath("$[1].coinId").value("BTC"));
    }

    /**
     * Builds a price response for tests.
     *
     * @param coinId coin symbol
     * @return response DTO
     */
    private PriceResponse response(String coinId) {
        return new PriceResponse(
                coinId, new BigDecimal("65000"), "USD", "MANUAL",
                LocalDateTime.of(2026, 4, 1, 12, 0));
    }
}
