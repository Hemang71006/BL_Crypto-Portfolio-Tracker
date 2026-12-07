package com.example.cryptotracker.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.PortfolioService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the portfolio valuation endpoint. They verify the JSON
 * contract, position details, empty portfolios and missing-user errors.
 */
@WebMvcTest(PortfolioController.class)
class PortfolioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PortfolioService portfolioService;

    /**
     * Verifies the valuation response contract.
     */
    @Test
    void getPortfolioReturnsValuation() throws Exception {
        when(portfolioService.getPortfolio("u1")).thenReturn(valuation());

        mockMvc.perform(get("/users/u1/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("u1"))
                .andExpect(jsonPath("$.totalInvested").value(22500))
                .andExpect(jsonPath("$.currentValue").value(32500))
                .andExpect(jsonPath("$.profitLoss").value(10000))
                .andExpect(jsonPath("$.profitLossPercentage").value(44.44));
    }

    /**
     * Verifies that positions are included in the response.
     */
    @Test
    void getPortfolioIncludesPositions() throws Exception {
        when(portfolioService.getPortfolio("u1")).thenReturn(valuation());

        mockMvc.perform(get("/users/u1/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holdings[0].coinId").value("BTC"))
                .andExpect(jsonPath("$.holdings[0].quantity").value(0.5))
                .andExpect(jsonPath("$.holdings[0].priceAvailable").value(true));
    }

    /**
     * Verifies that an empty portfolio is returned with zero totals.
     */
    @Test
    void getPortfolioReturnsZeroTotalsForEmptyPortfolio() throws Exception {
        when(portfolioService.getPortfolio("u2")).thenReturn(new PortfolioResponse(
                "u2",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                new BigDecimal("0.00"),
                List.of()));

        mockMvc.perform(get("/users/u2/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holdings").isEmpty())
                .andExpect(jsonPath("$.totalInvested").value(0));
    }

    /**
     * Verifies the 404 response for a missing user.
     */
    @Test
    void getPortfolioReturnsNotFoundForMissingUser() throws Exception {
        when(portfolioService.getPortfolio("missing"))
                .thenThrow(new ResourceNotFoundException("User not found with id 'missing'"));

        mockMvc.perform(get("/users/missing/portfolio"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id 'missing'"));
    }

    /**
     * Verifies the error status code for missing users.
     */
    @Test
    void getPortfolioErrorHasNotFoundStatus() throws Exception {
        when(portfolioService.getPortfolio("missing"))
                .thenThrow(new ResourceNotFoundException("User not found with id 'missing'"));

        mockMvc.perform(get("/users/missing/portfolio"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/users/missing/portfolio"));
    }

    /**
     * Builds a valuation response for tests.
     *
     * @return portfolio valuation
     */
    private PortfolioResponse valuation() {
        return new PortfolioResponse(
                "u1",
                new BigDecimal("22500"),
                new BigDecimal("32500"),
                new BigDecimal("10000"),
                new BigDecimal("44.44"),
                List.of(new PortfolioHoldingResponse(
                        "BTC",
                        new BigDecimal("0.5"),
                        new BigDecimal("22500"),
                        new BigDecimal("32500"),
                        new BigDecimal("10000"),
                        true)));
    }
}
