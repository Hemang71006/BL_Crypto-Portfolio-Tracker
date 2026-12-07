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

import com.example.cryptotracker.dto.request.HoldingCreateRequest;
import com.example.cryptotracker.dto.request.HoldingUpdateRequest;
import com.example.cryptotracker.dto.response.HoldingResponse;
import com.example.cryptotracker.service.HoldingService;

import jakarta.validation.Valid;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller for user holdings. It exposes creation and retrieval under
 * the user resource path and delegates all validation and persistence rules to
 * the holding service.
 */
@RestController
public class HoldingController {

    private final HoldingService holdingService;

    /**
     * Creates the controller with its holding service dependency.
     *
     * @param holdingService holdings business service
     */
    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    /**
     * Adds a holding for a user.
     *
     * @param userId  owner user id
     * @param request validated holding request
     * @return the created holding with HTTP 201
     */
    @PostMapping("/users/{userId}/holdings")
    public ResponseEntity<HoldingResponse> create(
            @PathVariable String userId,
            @Valid @RequestBody HoldingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(holdingService.create(userId, request));
    }

    /**
     * Returns all holdings for a user.
     *
     * @param userId owner user id
     * @return holdings ordered by newest purchase first
     */
    @GetMapping("/users/{userId}/holdings")
    public ResponseEntity<List<HoldingResponse>> getByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(holdingService.getByUserId(userId));
    }

    /**
     * Updates an existing holding owned by a user.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     * @param request   validated update request
     * @return the updated holding
     */
    @PutMapping("/users/{userId}/holdings/{holdingId}")
    public ResponseEntity<HoldingResponse> update(
            @PathVariable String userId,
            @PathVariable String holdingId,
            @Valid @RequestBody HoldingUpdateRequest request) {
        return ResponseEntity.ok(holdingService.update(userId, holdingId, request));
    }

    /**
     * Deletes a holding owned by a user.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     */
    @DeleteMapping("/users/{userId}/holdings/{holdingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String userId, @PathVariable String holdingId) {
        holdingService.delete(userId, holdingId);
    }
}
