package com.example.cryptotracker.service;

import com.example.cryptotracker.dto.response.DashboardResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Dashboard
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for the consolidated user dashboard. It aggregates the
 * portfolio, transaction, alert and watchlist features into one read model.
 */
public interface DashboardService {

    /**
     * Builds the dashboard snapshot for a user.
     *
     * @param userId owner user id
     * @return consolidated dashboard
     */
    DashboardResponse getDashboard(String userId);
}
