package com.example.cryptotracker.service;

import com.example.cryptotracker.dto.response.PortfolioResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for valuing a user's holdings against the latest recorded
 * market prices and reporting overall profit or loss.
 */
public interface PortfolioService {

    /**
     * Builds the current valuation snapshot for a user.
     *
     * @param userId owner user id
     * @return portfolio valuation
     */
    PortfolioResponse getPortfolio(String userId);
}
