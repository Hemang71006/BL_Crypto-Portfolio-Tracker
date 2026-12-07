package com.example.cryptotracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.response.ProfitLossResponse;
import com.example.cryptotracker.service.AnalyticsService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller exposing the profit and loss report for a user. The report
 * includes every position plus the best and worst performers.
 */
@RestController
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    /**
     * Creates the controller with its analytics service dependency.
     *
     * @param analyticsService profit/loss analytics service
     */
    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * Returns the profit/loss report for a user.
     *
     * @param userId owner user id
     * @return profit/loss report
     */
    @GetMapping("/users/{userId}/analytics/profit-loss")
    public ResponseEntity<ProfitLossResponse> getProfitLossReport(@PathVariable String userId) {
        return ResponseEntity.ok(analyticsService.getProfitLossReport(userId));
    }
}
