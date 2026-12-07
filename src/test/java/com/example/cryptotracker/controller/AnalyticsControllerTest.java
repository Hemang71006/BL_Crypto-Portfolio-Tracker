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

import com.example.cryptotracker.dto.response.CoinPerformanceResponse;
import com.example.cryptotracker.dto.response.ProfitLossResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.AnalyticsService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the profit/loss report endpoint. They verify totals,
 * performer highlights, position details and missing-user errors.
 */
@WebMvcTest(AnalyticsController.class)
class AnalyticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnalyticsService analyticsService;

    /**
     * Verifies the report totals in the JSON response.
     */
    @Test
    void getReportReturnsTotals() throws Exception {
        when(analyticsService.getProfitLossReport("u1")).thenReturn(report());

        mockMvc.perform(get("/users/u1/analytics/profit-loss"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvested").value(300))
                .andExpect(jsonPath("$.currentValue").value(330))
                .andExpect(jsonPath("$.profitLoss").value(30));
    }

    /**
     * Verifies the best performer highlight.
     */
    @Test
    void getReportReturnsBestPerformer() throws Exception {
        when(analyticsService.getProfitLossReport("u1")).thenReturn(report());

        mockMvc.perform(get("/users/u1/analytics/profit-loss"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestPerformer.coinId").value("BTC"))
                .andExpect(jsonPath("$.bestPerformer.profitLossPercentage").value(50.00));
    }

    /**
     * Verifies the worst performer highlight.
     */
    @Test
    void getReportReturnsWorstPerformer() throws Exception {
        when(analyticsService.getProfitLossReport("u1")).thenReturn(report());

        mockMvc.perform(get("/users/u1/analytics/profit-loss"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.worstPerformer.coinId").value("ETH"));
    }

    /**
     * Verifies the complete position breakdown.
     */
    @Test
    void getReportReturnsPositions() throws Exception {
        when(analyticsService.getProfitLossReport("u1")).thenReturn(report());

        mockMvc.perform(get("/users/u1/analytics/profit-loss"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.positions.length()").value(2))
                .andExpect(jsonPath("$.positions[0].coinId").value("BTC"));
    }

    /**
     * Verifies the 404 response for a missing user.
     */
    @Test
    void getReportReturnsNotFoundForMissingUser() throws Exception {
        when(analyticsService.getProfitLossReport("missing"))
                .thenThrow(new ResourceNotFoundException("User not found with id 'missing'"));

        mockMvc.perform(get("/users/missing/analytics/profit-loss"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id 'missing'"));
    }

    /**
     * Builds a deterministic report.
     *
     * @return report DTO
     */
    private ProfitLossResponse report() {
        CoinPerformanceResponse best = performance("BTC", "100", "150", "50.00");
        CoinPerformanceResponse worst = performance("ETH", "200", "180", "-10.00");

        return new ProfitLossResponse(
                "u1",
                new BigDecimal("300"),
                new BigDecimal("330"),
                new BigDecimal("30"),
                new BigDecimal("10.00"),
                best,
                worst,
                List.of(best, worst));
    }

    /**
     * Builds one performer record.
     *
     * @param coinId   coin symbol
     * @param invested invested amount
     * @param value    current value
     * @param percent  percentage return
     * @return performance DTO
     */
    private CoinPerformanceResponse performance(
            String coinId, String invested, String value, String percent) {
        BigDecimal investedAmount = new BigDecimal(invested);
        BigDecimal currentValue = new BigDecimal(value);
        return new CoinPerformanceResponse(
                coinId,
                BigDecimal.ONE,
                investedAmount,
                currentValue,
                currentValue.subtract(investedAmount),
                new BigDecimal(percent),
                true);
    }
}
