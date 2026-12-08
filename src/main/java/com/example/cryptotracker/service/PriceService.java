package com.example.cryptotracker.service;

import java.time.LocalDateTime;
import java.util.List;

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceHistoryResponse;
import com.example.cryptotracker.dto.response.PriceResponse;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Service contract for maintaining the latest market price of supported
 * coins. Portfolio valuation and profit/loss features read prices through this
 * abstraction.
 */
public interface PriceService {

    /**
     * Records or replaces the latest price for a coin.
     *
     * @param coinId  coin symbol
     * @param request validated price request
     * @return the stored price
     */
    PriceResponse upsert(String coinId, PriceUpsertRequest request);

    /**
     * Returns the latest price for a coin.
     *
     * @param coinId coin symbol
     * @return the stored price
     */
    PriceResponse getByCoinId(String coinId);

    /**
     * Returns every recorded price ordered by coin symbol.
     *
     * @return sorted price list
     */
    List<PriceResponse> getAll();

    /**
     * Returns historical samples for a coin. When both bounds are supplied the
     * result is restricted to the inclusive window, otherwise every sample is
     * returned from newest to oldest.
     *
     * @param coinId coin symbol
     * @param from   optional inclusive start instant
     * @param to     optional inclusive end instant
     * @return matching historical samples
     */
    List<PriceHistoryResponse> getHistory(String coinId, LocalDateTime from, LocalDateTime to);
}
