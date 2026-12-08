package com.example.cryptotracker.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.CoinCreateRequest;
import com.example.cryptotracker.dto.request.CoinUpdateRequest;
import com.example.cryptotracker.dto.response.CoinResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceInUseException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Coin;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.service.CoinService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the coin master service. Symbols are normalized to upper
 * case, duplicates are rejected at both service and database level, and
 * missing coins produce a consistent not-found error.
 */
@Service
public class CoinServiceImpl implements CoinService {

    // Collections that may hold a reference to a coin symbol. The names match
    // the MongoDB collection names used by the corresponding document models.
    private static final String HOLDINGS_COLLECTION = "holdings";
    private static final String PRICES_COLLECTION = "prices";
    private static final String PRICE_HISTORY_COLLECTION = "price_history";
    private static final String ALERTS_COLLECTION = "alerts";
    private static final String TRANSACTIONS_COLLECTION = "transactions";
    private static final String WATCHLISTS_COLLECTION = "watchlists";

    private final CoinRepository coinRepository;
    private final MongoTemplate mongoTemplate;

    /**
     * Creates the service with its repository and query dependencies.
     *
     * @param coinRepository MongoDB coin repository
     * @param mongoTemplate  template used for cross-collection reference checks
     */
    public CoinServiceImpl(CoinRepository coinRepository, MongoTemplate mongoTemplate) {
        this.coinRepository = coinRepository;
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * Adds a new coin after normalizing and checking its symbol.
     *
     * @param request validated create request
     * @return the created coin
     */
    @Override
    public CoinResponse create(CoinCreateRequest request) {
        String symbol = normalizeSymbol(request.symbol());

        if (coinRepository.existsById(symbol) || coinRepository.existsBySymbol(symbol)) {
            throw duplicateCoin(symbol);
        }

        Coin coin = new Coin(symbol, request.name().trim(), normalizeCategory(request.category()));

        try {
            // The unique symbol index also covers concurrent create requests.
            coin = coinRepository.save(coin);
        } catch (DuplicateKeyException exception) {
            throw duplicateCoin(symbol);
        }

        return mapToResponse(coin);
    }

    /**
     * Returns all coins in symbol order.
     *
     * @return sorted coin list
     */
    @Override
    public List<CoinResponse> getAll() {
        return coinRepository.findAllByOrderBySymbolAsc().stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Returns a coin by symbol.
     *
     * @param id coin symbol
     * @return the matching coin
     */
    @Override
    public CoinResponse getById(String id) {
        return mapToResponse(findCoin(id));
    }

    /**
     * Updates the editable display fields of a coin.
     *
     * @param id      coin symbol
     * @param request validated update request
     * @return the updated coin
     */
    @Override
    public CoinResponse update(String id, CoinUpdateRequest request) {
        Coin coin = findCoin(id);
        coin.setName(request.name().trim());
        coin.setCategory(normalizeCategory(request.category()));
        return mapToResponse(coinRepository.save(coin));
    }

    /**
     * Deletes a coin from the master list only when no other collection refers
     * to it. Dependent records are never removed automatically.
     *
     * @param id coin symbol
     */
    @Override
    public void delete(String id) {
        Coin coin = findCoin(id);
        String symbol = coin.getId();
        List<String> references = findReferences(symbol);

        if (!references.isEmpty()) {
            throw new ResourceInUseException(
                    "Coin '" + symbol + "' cannot be deleted because it is referenced by "
                            + String.join(", ", references));
        }

        coinRepository.delete(coin);
    }

    /**
     * Collects the collections that still reference the supplied coin symbol.
     *
     * @param symbol normalized coin symbol
     * @return names of referencing collections, empty when deletion is safe
     */
    private List<String> findReferences(String symbol) {
        List<String> references = new ArrayList<>();

        if (hasCoinIdReference(HOLDINGS_COLLECTION, symbol)) {
            references.add(HOLDINGS_COLLECTION);
        }
        if (hasCoinIdReference(PRICES_COLLECTION, symbol)) {
            references.add(PRICES_COLLECTION);
        }
        if (hasCoinIdReference(PRICE_HISTORY_COLLECTION, symbol)) {
            references.add(PRICE_HISTORY_COLLECTION);
        }
        if (hasCoinIdReference(ALERTS_COLLECTION, symbol)) {
            references.add(ALERTS_COLLECTION);
        }
        if (hasCoinIdReference(TRANSACTIONS_COLLECTION, symbol)) {
            references.add(TRANSACTIONS_COLLECTION);
        }
        if (hasWatchlistReference(symbol)) {
            references.add(WATCHLISTS_COLLECTION);
        }

        return references;
    }

    /**
     * Checks a collection whose documents carry a single {@code coinId} field.
     *
     * @param collection MongoDB collection name
     * @param symbol     normalized coin symbol
     * @return true when at least one document references the symbol
     */
    private boolean hasCoinIdReference(String collection, String symbol) {
        Query query = Query.query(Criteria.where("coinId").is(symbol));
        return mongoTemplate.count(query, collection) > 0;
    }

    /**
     * Checks the watchlist collection, where coin symbols live in an array.
     *
     * @param symbol normalized coin symbol
     * @return true when at least one watchlist contains the symbol
     */
    private boolean hasWatchlistReference(String symbol) {
        Query query = Query.query(Criteria.where("coinIds").is(symbol));
        return mongoTemplate.count(query, WATCHLISTS_COLLECTION) > 0;
    }

    /**
     * Loads a coin or raises the shared not-found exception.
     *
     * @param id coin symbol
     * @return persisted coin
     */
    private Coin findCoin(String id) {
        String symbol = normalizeSymbol(id);
        return coinRepository.findById(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Coin not found with id '" + symbol + "'"));
    }

    /**
     * Normalizes symbols so lookups are case-insensitive.
     *
     * @param symbol raw symbol
     * @return upper-case symbol
     */
    private String normalizeSymbol(String symbol) {
        return symbol.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Normalizes optional category text.
     *
     * @param category raw category
     * @return trimmed category or null when absent
     */
    private String normalizeCategory(String category) {
        if (category == null || category.isBlank()) {
            return null;
        }
        return category.trim();
    }

    /**
     * Converts a coin document into its API representation.
     *
     * @param coin persisted coin
     * @return response DTO
     */
    private CoinResponse mapToResponse(Coin coin) {
        return new CoinResponse(coin.getId(), coin.getName(), coin.getSymbol(), coin.getCategory());
    }

    /**
     * Builds the standard duplicate-coin exception.
     *
     * @param symbol conflicting symbol
     * @return duplicate-resource exception
     */
    private DuplicateResourceException duplicateCoin(String symbol) {
        return new DuplicateResourceException("A coin with symbol '" + symbol + "' already exists");
    }
}
