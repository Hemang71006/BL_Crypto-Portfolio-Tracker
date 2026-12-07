package com.example.cryptotracker.service;

import java.util.List;

import com.example.cryptotracker.dto.request.CoinCreateRequest;
import com.example.cryptotracker.dto.request.CoinUpdateRequest;
import com.example.cryptotracker.dto.response.CoinResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for maintaining the supported cryptocurrency master list.
 * Holdings and alerts use coin symbols, so this service controls creation,
 * lookup, updates and deletion of valid coin references.
 */
public interface CoinService {

    /**
     * Adds a coin to the master list.
     *
     * @param request validated create request
     * @return the created coin
     */
    CoinResponse create(CoinCreateRequest request);

    /**
     * Returns all supported coins ordered by symbol.
     *
     * @return sorted coin list
     */
    List<CoinResponse> getAll();

    /**
     * Returns a coin by symbol.
     *
     * @param id coin symbol
     * @return the matching coin
     */
    CoinResponse getById(String id);

    /**
     * Updates a coin's display information.
     *
     * @param id      coin symbol
     * @param request validated update request
     * @return the updated coin
     */
    CoinResponse update(String id, CoinUpdateRequest request);

    /**
     * Deletes a coin from the master list.
     *
     * @param id coin symbol
     */
    void delete(String id);
}
