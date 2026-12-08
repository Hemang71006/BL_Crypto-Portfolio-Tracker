package com.example.cryptotracker.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceHistoryResponse;
import com.example.cryptotracker.dto.response.PriceResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.model.PriceHistory;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.PriceHistoryRepository;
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
    private final PriceHistoryRepository priceHistoryRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param coinPriceRepository    MongoDB latest-price repository
     * @param coinRepository         MongoDB coin repository
     * @param priceHistoryRepository MongoDB historical-price repository
     */
    public PriceServiceImpl(
            CoinPriceRepository coinPriceRepository,
            CoinRepository coinRepository,
            PriceHistoryRepository priceHistoryRepository) {
        this.coinPriceRepository = coinPriceRepository;
        this.coinRepository = coinRepository;
        this.priceHistoryRepository = priceHistoryRepository;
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
     * Returns historical samples for a coin, optionally limited to a time
     * window. Both bounds must be supplied together and must be ordered.
     *
     * @param coinId coin symbol
     * @param from   optional inclusive start instant
     * @param to     optional inclusive end instant
     * @return matching historical samples
     */
    @Override
    public List<PriceHistoryResponse> getHistory(String coinId, LocalDateTime from, LocalDateTime to) {
        String symbol = normalizeSymbol(coinId);
        validateRange(from, to);
        requireCoin(symbol);

        List<PriceHistory> history;
        if (from == null) {
            history = priceHistoryRepository.findByCoinIdOrderByRecordedAtDesc(symbol);
        } else {
            history = priceHistoryRepository
                    .findByCoinIdAndRecordedAtGreaterThanEqualAndRecordedAtLessThanEqualOrderByRecordedAtAsc(
                            symbol, from, to);
        }

        return history.stream().map(this::mapHistoryToResponse).toList();
    }

    /**
     * Validates optional date-range parameters.
     *
     * @param from optional inclusive start instant
     * @param to   optional inclusive end instant
     */
    private void validateRange(LocalDateTime from, LocalDateTime to) {
        if ((from == null) != (to == null)) {
            throw new IllegalArgumentException("Both 'from' and 'to' must be supplied together");
        }
        if (from != null && from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must not be after 'to'");
        }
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

    /**
     * Converts a historical price document into its API representation.
     *
     * @param price persisted historical sample
     * @return response DTO
     */
    private PriceHistoryResponse mapHistoryToResponse(PriceHistory price) {
        return new PriceHistoryResponse(
                price.getCoinId(),
                price.getPrice(),
                price.getCurrency(),
                price.getRecordedAt(),
                price.getSource());
    }
}
