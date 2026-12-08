package com.example.cryptotracker.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.WatchlistAddRequest;
import com.example.cryptotracker.dto.response.WatchlistResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Watchlist;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.repository.WatchlistRepository;
import com.example.cryptotracker.service.WatchlistService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the watchlist service. It validates the user and coin,
 * normalizes symbols, prevents duplicate entries and lazily creates the
 * watchlist document on first use.
 */
@Service
public class WatchlistServiceImpl implements WatchlistService {

    private final WatchlistRepository watchlistRepository;
    private final UserRepository userRepository;
    private final CoinRepository coinRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param watchlistRepository MongoDB watchlist repository
     * @param userRepository      MongoDB user repository
     * @param coinRepository      MongoDB coin repository
     */
    public WatchlistServiceImpl(
            WatchlistRepository watchlistRepository,
            UserRepository userRepository,
            CoinRepository coinRepository) {
        this.watchlistRepository = watchlistRepository;
        this.userRepository = userRepository;
        this.coinRepository = coinRepository;
    }

    /**
     * Returns the watchlist, creating an empty one when absent.
     *
     * @param userId owner user id
     * @return the watchlist
     */
    @Override
    public WatchlistResponse getWatchlist(String userId) {
        requireUser(userId);
        return mapToResponse(findOrCreate(userId));
    }

    /**
     * Adds a coin to the watchlist.
     *
     * @param userId  owner user id
     * @param request validated add request
     * @return the updated watchlist
     */
    @Override
    public WatchlistResponse addCoin(String userId, WatchlistAddRequest request) {
        requireUser(userId);
        String coinId = normalizeCoinId(request.coinId());
        requireCoin(coinId);

        Watchlist watchlist = findOrCreate(userId);
        if (watchlist.getCoinIds().contains(coinId)) {
            throw new DuplicateResourceException(
                    "Coin '" + coinId + "' is already on the watchlist");
        }

        watchlist.getCoinIds().add(coinId);
        watchlist.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(save(watchlist));
    }

    /**
     * Removes a coin from the watchlist.
     *
     * @param userId owner user id
     * @param coinId coin symbol
     * @return the updated watchlist
     */
    @Override
    public WatchlistResponse removeCoin(String userId, String coinId) {
        requireUser(userId);
        String symbol = normalizeCoinId(coinId);

        Watchlist watchlist = watchlistRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Watchlist not found for user '" + userId + "'"));

        if (!watchlist.getCoinIds().remove(symbol)) {
            throw new ResourceNotFoundException(
                    "Coin '" + symbol + "' is not on the watchlist");
        }

        watchlist.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(watchlistRepository.save(watchlist));
    }

    /**
     * Counts the coins on a user's watchlist without creating the watchlist
     * document when it does not exist yet.
     *
     * @param userId owner user id
     * @return number of watchlisted coins
     */
    @Override
    public int countCoins(String userId) {
        requireUser(userId);
        return watchlistRepository.findByUserId(userId)
                .map(watchlist -> watchlist.getCoinIds().size())
                .orElse(0);
    }

    /**
     * Finds the watchlist or creates a new in-memory instance.
     *
     * @param userId owner user id
     * @return existing or new watchlist
     */
    private Watchlist findOrCreate(String userId) {
        return watchlistRepository.findByUserId(userId)
                .orElseGet(() -> new Watchlist(userId));
    }

    /**
     * Saves the watchlist, retrying once if a concurrent request created it.
     *
     * @param watchlist watchlist to persist
     * @return saved watchlist
     */
    private Watchlist save(Watchlist watchlist) {
        try {
            return watchlistRepository.save(watchlist);
        } catch (DuplicateKeyException exception) {
            Watchlist existing = watchlistRepository.findByUserId(watchlist.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Watchlist not found for user '" + watchlist.getUserId() + "'"));

            List<String> coinIds = new ArrayList<>(existing.getCoinIds());
            for (String coinId : watchlist.getCoinIds()) {
                if (!coinIds.contains(coinId)) {
                    coinIds.add(coinId);
                }
            }

            existing.setCoinIds(coinIds);
            existing.setUpdatedAt(watchlist.getUpdatedAt());
            return watchlistRepository.save(existing);
        }
    }

    /**
     * Ensures the user exists.
     *
     * @param userId owner user id
     */
    private void requireUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id '" + userId + "'");
        }
    }

    /**
     * Ensures the coin exists.
     *
     * @param coinId coin symbol
     */
    private void requireCoin(String coinId) {
        if (!coinRepository.existsById(coinId)) {
            throw new ResourceNotFoundException("Coin not found with id '" + coinId + "'");
        }
    }

    /**
     * Normalizes coin symbols.
     *
     * @param coinId raw coin symbol
     * @return upper-case symbol
     */
    private String normalizeCoinId(String coinId) {
        return coinId.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Converts a watchlist document into its API representation.
     *
     * @param watchlist persisted watchlist
     * @return response DTO
     */
    private WatchlistResponse mapToResponse(Watchlist watchlist) {
        return new WatchlistResponse(
                watchlist.getId(),
                watchlist.getUserId(),
                List.copyOf(watchlist.getCoinIds()),
                watchlist.getCreatedAt(),
                watchlist.getUpdatedAt());
    }
}
