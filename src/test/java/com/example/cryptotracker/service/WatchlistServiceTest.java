package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.WatchlistAddRequest;
import com.example.cryptotracker.dto.response.WatchlistResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Watchlist;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.repository.WatchlistRepository;
import com.example.cryptotracker.service.impl.WatchlistServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for WatchlistServiceImpl. They verify lazy creation, normalized
 * additions, duplicate protection, removals and reference validation.
 */
@ExtendWith(MockitoExtension.class)
class WatchlistServiceTest {

    @Mock
    private WatchlistRepository watchlistRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CoinRepository coinRepository;

    @InjectMocks
    private WatchlistServiceImpl watchlistService;

    /**
     * Verifies retrieval of an existing watchlist.
     */
    @Test
    void getWatchlistReturnsExistingList() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1"))
                .thenReturn(Optional.of(watchlist("u1", List.of("BTC"))));

        WatchlistResponse response = watchlistService.getWatchlist("u1");

        assertThat(response.coinIds()).containsExactly("BTC");
    }

    /**
     * Verifies that a missing watchlist is returned as an empty list.
     */
    @Test
    void getWatchlistReturnsEmptyListWhenAbsent() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1")).thenReturn(Optional.empty());

        assertThat(watchlistService.getWatchlist("u1").coinIds()).isEmpty();
    }

    /**
     * Verifies that a missing user is rejected.
     */
    @Test
    void getWatchlistRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> watchlistService.getWatchlist("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Verifies that additions normalize the coin symbol.
     */
    @Test
    void addCoinNormalizesSymbol() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1"))
                .thenReturn(Optional.of(watchlist("u1", List.of())));
        when(watchlistRepository.save(any(Watchlist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WatchlistResponse response = watchlistService.addCoin(
                "u1", new WatchlistAddRequest(" btc "));

        assertThat(response.coinIds()).containsExactly("BTC");
    }

    /**
     * Verifies that a coin can be added only once.
     */
    @Test
    void addCoinRejectsDuplicate() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1"))
                .thenReturn(Optional.of(watchlist("u1", List.of("BTC"))));

        assertThatThrownBy(() -> watchlistService.addCoin("u1", new WatchlistAddRequest("BTC")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("BTC");

        verify(watchlistRepository, never()).save(any(Watchlist.class));
    }

    /**
     * Verifies that unknown coins are rejected.
     */
    @Test
    void addCoinRejectsUnknownCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> watchlistService.addCoin("u1", new WatchlistAddRequest("DOGE")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");
    }

    /**
     * Verifies that removal updates the watchlist.
     */
    @Test
    void removeCoinRemovesEntry() {
        Watchlist stored = watchlist("u1", List.of("BTC", "ETH"));
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1")).thenReturn(Optional.of(stored));
        when(watchlistRepository.save(any(Watchlist.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        WatchlistResponse response = watchlistService.removeCoin("u1", "btc");

        assertThat(response.coinIds()).containsExactly("ETH");
    }

    /**
     * Verifies that removing an absent coin is reported.
     */
    @Test
    void removeCoinRejectsCoinNotOnList() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1"))
                .thenReturn(Optional.of(watchlist("u1", List.of("BTC"))));

        assertThatThrownBy(() -> watchlistService.removeCoin("u1", "ETH"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ETH");
    }

    /**
     * Verifies that removal without a watchlist is reported.
     */
    @Test
    void removeCoinRejectsMissingWatchlist() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> watchlistService.removeCoin("u1", "BTC"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("u1");
    }

    /**
     * Verifies that counting an existing watchlist returns its coin count.
     */
    @Test
    void countCoinsReturnsExistingListSize() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1"))
                .thenReturn(Optional.of(watchlist("u1", List.of("BTC", "ETH"))));

        assertThat(watchlistService.countCoins("u1")).isEqualTo(2);
    }

    /**
     * Verifies that counting a missing watchlist returns zero without
     * creating a new document.
     */
    @Test
    void countCoinsReturnsZeroWhenWatchlistIsAbsent() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(watchlistRepository.findByUserId("u1")).thenReturn(Optional.empty());

        assertThat(watchlistService.countCoins("u1")).isZero();

        verify(watchlistRepository, never()).save(any(Watchlist.class));
    }

    /**
     * Verifies that counting a missing user's watchlist is rejected.
     */
    @Test
    void countCoinsRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> watchlistService.countCoins("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Builds a watchlist document.
     *
     * @param userId  owner user id
     * @param coinIds followed coins
     * @return watchlist document
     */
    private Watchlist watchlist(String userId, List<String> coinIds) {
        Watchlist watchlist = new Watchlist(userId);
        watchlist.setCoinIds(new ArrayList<>(coinIds));
        return watchlist;
    }
}
