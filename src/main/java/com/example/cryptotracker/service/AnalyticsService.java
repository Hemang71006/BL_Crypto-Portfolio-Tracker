package com.example.cryptotracker.service;

import com.example.cryptotracker.dto.response.ProfitLossResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Profit/Loss Analytics
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for profit and loss analytics. It builds on portfolio
 * valuation to report per-coin returns and identify the strongest and weakest
 * positions.
 */
public interface AnalyticsService {

    /**
     * Builds the profit/loss report for a user.
     *
     * @param userId owner user id
     * @return profit/loss report
     */
    ProfitLossResponse getProfitLossReport(String userId);
}
