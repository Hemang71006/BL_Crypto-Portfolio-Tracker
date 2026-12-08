package com.example.cryptotracker.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceHistoryResponse;
import com.example.cryptotracker.dto.response.PriceResponse;
import com.example.cryptotracker.service.PriceService;

import jakarta.validation.Valid;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller exposing the latest market prices. Prices are upserted per
 * coin under the coin resource and can be listed in one call for dashboards.
 */
@RestController
public class PriceController {

    private final PriceService priceService;

    /**
     * Creates the controller with its price service dependency.
     *
     * @param priceService price business service
     */
    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    /**
     * Records or refreshes a coin price.
     *
     * @param coinId  coin symbol
     * @param request validated price request
     * @return the stored price
     */
    @PutMapping("/coins/{coinId}/price")
    public ResponseEntity<PriceResponse> upsert(
            @PathVariable String coinId,
            @Valid @RequestBody PriceUpsertRequest request) {
        return ResponseEntity.ok(priceService.upsert(coinId, request));
    }

    /**
     * Returns the latest price of a coin.
     *
     * @param coinId coin symbol
     * @return the stored price
     */
    @GetMapping("/coins/{coinId}/price")
    public ResponseEntity<PriceResponse> getByCoinId(@PathVariable String coinId) {
        return ResponseEntity.ok(priceService.getByCoinId(coinId));
    }

    /**
     * Returns every recorded price.
     *
     * @return sorted price list
     */
    @GetMapping("/prices")
    public ResponseEntity<List<PriceResponse>> getAll() {
        return ResponseEntity.ok(priceService.getAll());
    }

    /**
     * Returns historical price samples for a coin. Both optional bounds use ISO
     * date-time format and must be supplied together.
     *
     * @param coinId coin symbol
     * @param from   optional inclusive start instant
     * @param to     optional inclusive end instant
     * @return matching historical samples
     */
    @GetMapping("/coins/{coinId}/price/history")
    public ResponseEntity<List<PriceHistoryResponse>> getHistory(
            @PathVariable String coinId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(priceService.getHistory(coinId, from, to));
    }
}
