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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.cryptotracker.dto.request.CoinCreateRequest;
import com.example.cryptotracker.dto.request.CoinUpdateRequest;
import com.example.cryptotracker.dto.response.CoinResponse;
import com.example.cryptotracker.service.CoinService;

import jakarta.validation.Valid;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * REST controller for the supported cryptocurrency master list. It validates
 * incoming requests, delegates business rules to CoinService and returns the
 * appropriate HTTP status codes.
 */
@RestController
@RequestMapping("/coins")
public class CoinController {

    private final CoinService coinService;

    /**
     * Creates the controller with its coin service dependency.
     *
     * @param coinService coin master service
     */
    public CoinController(CoinService coinService) {
        this.coinService = coinService;
    }

    /**
     * Adds a coin to the master list.
     *
     * @param request validated create request
     * @return the created coin with HTTP 201
     */
    @PostMapping
    public ResponseEntity<CoinResponse> create(@Valid @RequestBody CoinCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(coinService.create(request));
    }

    /**
     * Returns all supported coins.
     *
     * @return sorted coin list
     */
    @GetMapping
    public ResponseEntity<List<CoinResponse>> getAll() {
        return ResponseEntity.ok(coinService.getAll());
    }

    /**
     * Returns a coin by symbol.
     *
     * @param id coin symbol
     * @return the matching coin
     */
    @GetMapping("/{id}")
    public ResponseEntity<CoinResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(coinService.getById(id));
    }

    /**
     * Updates a coin's display information.
     *
     * @param id      coin symbol
     * @param request validated update request
     * @return the updated coin
     */
    @PutMapping("/{id}")
    public ResponseEntity<CoinResponse> update(
            @PathVariable String id,
            @Valid @RequestBody CoinUpdateRequest request) {
        return ResponseEntity.ok(coinService.update(id, request));
    }

    /**
     * Deletes a coin from the master list.
     *
     * @param id coin symbol
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        coinService.delete(id);
    }
}
