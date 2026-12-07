package com.example.cryptotracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.request.WatchlistAddRequest;
import com.example.cryptotracker.dto.response.WatchlistResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.WatchlistService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the watchlist endpoints. They verify retrieval, addition,
 * removal, validation and duplicate/not-found errors.
 */
@WebMvcTest(WatchlistController.class)
class WatchlistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private WatchlistService watchlistService;

    /**
     * Verifies retrieval of the watchlist.
     */
    @Test
    void getWatchlistReturnsList() throws Exception {
        when(watchlistService.getWatchlist("u1")).thenReturn(response(List.of("BTC")));

        mockMvc.perform(get("/users/u1/watchlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("u1"))
                .andExpect(jsonPath("$.coinIds[0]").value("BTC"));
    }

    /**
     * Verifies an empty watchlist response.
     */
    @Test
    void getWatchlistReturnsEmptyList() throws Exception {
        when(watchlistService.getWatchlist("u1")).thenReturn(response(List.of()));

        mockMvc.perform(get("/users/u1/watchlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinIds").isEmpty());
    }

    /**
     * Verifies adding a coin.
     */
    @Test
    void addCoinReturnsUpdatedList() throws Exception {
        when(watchlistService.addCoin(eq("u1"), any(WatchlistAddRequest.class)))
                .thenReturn(response(List.of("BTC", "ETH")));

        mockMvc.perform(post("/users/u1/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WatchlistAddRequest("ETH"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinIds.length()").value(2));
    }

    /**
     * Verifies that a blank coin id is rejected.
     */
    @Test
    void addCoinRejectsBlankCoinId() throws Exception {
        mockMvc.perform(post("/users/u1/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WatchlistAddRequest(" "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.coinId").exists());

        verify(watchlistService, never()).addCoin(any(), any());
    }

    /**
     * Verifies the conflict response for a duplicate coin.
     */
    @Test
    void addCoinReturnsConflictForDuplicate() throws Exception {
        when(watchlistService.addCoin(eq("u1"), any(WatchlistAddRequest.class)))
                .thenThrow(new DuplicateResourceException("Coin 'BTC' is already on the watchlist"));

        mockMvc.perform(post("/users/u1/watchlist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new WatchlistAddRequest("BTC"))))
                .andExpect(status().isConflict());
    }

    /**
     * Verifies removing a coin.
     */
    @Test
    void removeCoinReturnsUpdatedList() throws Exception {
        when(watchlistService.removeCoin("u1", "BTC"))
                .thenReturn(response(List.of("ETH")));

        mockMvc.perform(delete("/users/u1/watchlist/BTC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinIds").value(
                        org.hamcrest.Matchers.contains("ETH")));
    }

    /**
     * Verifies the 404 response for a missing watchlist.
     */
    @Test
    void removeCoinReturnsNotFound() throws Exception {
        when(watchlistService.removeCoin("u1", "BTC"))
                .thenThrow(new ResourceNotFoundException("Watchlist not found for user 'u1'"));

        mockMvc.perform(delete("/users/u1/watchlist/BTC"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Watchlist not found for user 'u1'"));
    }

    /**
     * Builds a watchlist response.
     *
     * @param coinIds followed coins
     * @return response DTO
     */
    private WatchlistResponse response(List<String> coinIds) {
        return new WatchlistResponse(
                "w1",
                "u1",
                coinIds,
                LocalDateTime.of(2026, 3, 1, 8, 0),
                LocalDateTime.of(2026, 4, 1, 9, 0));
    }
}
