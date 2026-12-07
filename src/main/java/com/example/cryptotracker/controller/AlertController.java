package com.example.cryptotracker.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.request.AlertCreateRequest;
import com.example.cryptotracker.dto.request.AlertUpdateRequest;
import com.example.cryptotracker.dto.response.AlertResponse;
import com.example.cryptotracker.service.AlertService;

import jakarta.validation.Valid;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller for user price alerts. It supports creation, listing,
 * updates, deletion and on-demand evaluation against the latest prices.
 */
@RestController
public class AlertController {

    private final AlertService alertService;

    /**
     * Creates the controller with its alert service dependency.
     *
     * @param alertService price alert service
     */
    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Creates an alert for a user.
     *
     * @param userId  owner user id
     * @param request validated alert request
     * @return the created alert with HTTP 201
     */
    @PostMapping("/users/{userId}/alerts")
    public ResponseEntity<AlertResponse> create(
            @PathVariable String userId,
            @Valid @RequestBody AlertCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(alertService.create(userId, request));
    }

    /**
     * Returns every alert of a user.
     *
     * @param userId owner user id
     * @return alerts for the user
     */
    @GetMapping("/users/{userId}/alerts")
    public ResponseEntity<List<AlertResponse>> getByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(alertService.getByUserId(userId));
    }

    /**
     * Updates an owned alert.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     * @param request validated update request
     * @return the updated alert
     */
    @PutMapping("/users/{userId}/alerts/{alertId}")
    public ResponseEntity<AlertResponse> update(
            @PathVariable String userId,
            @PathVariable String alertId,
            @Valid @RequestBody AlertUpdateRequest request) {
        return ResponseEntity.ok(alertService.update(userId, alertId, request));
    }

    /**
     * Deletes an owned alert.
     *
     * @param userId  owner user id
     * @param alertId alert document id
     */
    @DeleteMapping("/users/{userId}/alerts/{alertId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String userId, @PathVariable String alertId) {
        alertService.delete(userId, alertId);
    }

    /**
     * Evaluates active alerts against the latest prices.
     *
     * @param userId owner user id
     * @return alerts that triggered
     */
    @PostMapping("/users/{userId}/alerts/evaluate")
    public ResponseEntity<List<AlertResponse>> evaluate(@PathVariable String userId) {
        return ResponseEntity.ok(alertService.evaluate(userId));
    }
}
