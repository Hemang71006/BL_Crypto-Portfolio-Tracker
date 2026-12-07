package com.example.cryptotracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.response.DashboardResponse;
import com.example.cryptotracker.service.DashboardService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Dashboard
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller exposing the consolidated user dashboard. One request
 * returns portfolio value, activity counts and the top performer.
 */
@RestController
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Creates the controller with its dashboard service dependency.
     *
     * @param dashboardService consolidated dashboard service
     */
    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Returns the dashboard snapshot for a user.
     *
     * @param userId owner user id
     * @return consolidated dashboard
     */
    @GetMapping("/users/{userId}/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(@PathVariable String userId) {
        return ResponseEntity.ok(dashboardService.getDashboard(userId));
    }
}
