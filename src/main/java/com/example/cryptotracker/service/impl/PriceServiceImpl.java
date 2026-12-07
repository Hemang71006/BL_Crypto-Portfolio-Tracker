package com.example.cryptotracker.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.service.PriceService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the price service. It verifies that the coin exists,
 * normalizes symbols and currencies, and keeps exactly one price document per
 * coin by updating the existing record when present.
 */
@Service
public class PriceServiceImpl implements PriceService {

    private final CoinPriceRepository coinPriceRepository;
    private final CoinRepository coinRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param coinPriceRepository MongoDB price repository
     * @param coinRepository      MongoDB coin repository
     */
    public PriceServiceImpl(CoinPriceRepository coinPriceRepository, CoinRepository coinRepository) {
        this.coinPriceRepository = coinPriceRepository;
        this.coinRepository = coinRepository;
    }

    /**
     * Stores or refreshes the price of an existing coin.
     *
     * @param coinId  coin symbol
     * @param request validated price request
     * @return the stored price
     */
    @Override
    public PriceResponse upsert(String coinId, PriceUpsertRequest request) {
        String symbol = normalizeSymbol(coinId);
        requireCoin(symbol);

        CoinPrice price = coinPriceRepository.findByCoinId(symbol).orElseGet(CoinPrice::new);
        price.setId(symbol);
        price.setCoinId(symbol);
        price.setPrice(request.price());
        price.setCurrency(request.currency().trim().toUpperCase(Locale.ROOT));
        price.setSource(normalizeSource(request.source()));
        price.setUpdatedAt(LocalDateTime.now());

        try {
            return mapToResponse(coinPriceRepository.save(price));
        } catch (DuplicateKeyException exception) {
            // A concurrent request created the same price document first.
            CoinPrice stored = coinPriceRepository.findByCoinId(symbol)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Price not found for coin '" + symbol + "'"));
            stored.setPrice(request.price());
            stored.setCurrency(price.getCurrency());
            stored.setSource(price.getSource());
            stored.setUpdatedAt(price.getUpdatedAt());
            return mapToResponse(coinPriceRepository.save(stored));
        }
    }

    /**
     * Returns the latest price of a coin.
     *
     * @param coinId coin symbol
     * @return the stored price
     */
    @Override
    public PriceResponse getByCoinId(String coinId) {
        String symbol = normalizeSymbol(coinId);
        return mapToResponse(coinPriceRepository.findByCoinId(symbol)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Price not found for coin '" + symbol + "'")));
    }

    /**
     * Returns all prices in symbol order.
     *
     * @return sorted price list
     */
    @Override
    public List<PriceResponse> getAll() {
        return coinPriceRepository.findAllByOrderByCoinIdAsc().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Ensures the coin exists in the master list.
     *
     * @param coinId coin symbol
     */
    private void requireCoin(String coinId) {
        if (!coinRepository.existsById(coinId)) {
            throw new ResourceNotFoundException("Coin not found with id '" + coinId + "'");
        }
    }

    /**
     * Normalizes symbols so lookups are case-insensitive.
     *
     * @param coinId raw symbol
     * @return upper-case symbol
     */
    private String normalizeSymbol(String coinId) {
        return coinId.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Normalizes the optional price source.
     *
     * @param source raw source
     * @return trimmed source or a default manual label
     */
    private String normalizeSource(String source) {
        if (source == null || source.isBlank()) {
            return "MANUAL";
        }
        return source.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Converts a price document into its API representation.
     *
     * @param price persisted price
     * @return response DTO
     */
    private PriceResponse mapToResponse(CoinPrice price) {
        return new PriceResponse(
                price.getCoinId(),
                price.getPrice(),
                price.getCurrency(),
                price.getSource(),
                price.getUpdatedAt());
    }
}
