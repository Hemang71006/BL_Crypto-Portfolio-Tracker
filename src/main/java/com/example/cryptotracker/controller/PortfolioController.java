package com.example.cryptotracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.service.PortfolioService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller exposing a user's portfolio valuation. The endpoint returns
 * invested capital, current value and profit or loss in a single call.
 */
@RestController
public class PortfolioController {

    private final PortfolioService portfolioService;

    /**
     * Creates the controller with its portfolio service dependency.
     *
     * @param portfolioService portfolio valuation service
     */
    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    /**
     * Returns the current valuation of a user's portfolio.
     *
     * @param userId owner user id
     * @return portfolio valuation
     */
    @GetMapping("/users/{userId}/portfolio")
    public ResponseEntity<PortfolioResponse> getPortfolio(@PathVariable String userId) {
        return ResponseEntity.ok(portfolioService.getPortfolio(userId));
    }
}
