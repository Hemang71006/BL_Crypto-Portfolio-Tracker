package com.example.cryptotracker.service;

import java.util.List;

import com.example.cryptotracker.dto.request.HoldingCreateRequest;
import com.example.cryptotracker.dto.request.HoldingUpdateRequest;
import com.example.cryptotracker.dto.response.HoldingResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for creating and retrieving user holdings. The service
 * validates that both the user and the coin exist before a holding is saved.
 */
public interface HoldingService {

    /**
     * Adds a holding for a user.
     *
     * @param userId  owner user id
     * @param request validated holding request
     * @return the created holding
     */
    HoldingResponse create(String userId, HoldingCreateRequest request);

    /**
     * Returns all holdings for a user.
     *
     * @param userId owner user id
     * @return holdings ordered by newest purchase first
     */
    List<HoldingResponse> getByUserId(String userId);

    /**
     * Updates an existing holding owned by the given user.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     * @param request   validated update request
     * @return the updated holding
     */
    HoldingResponse update(String userId, String holdingId, HoldingUpdateRequest request);

    /**
     * Deletes a holding owned by the given user.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     */
    void delete(String userId, String holdingId);
}
