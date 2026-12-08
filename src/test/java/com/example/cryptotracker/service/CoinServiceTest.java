package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import com.example.cryptotracker.dto.request.CoinCreateRequest;
import com.example.cryptotracker.dto.request.CoinUpdateRequest;
import com.example.cryptotracker.dto.response.CoinResponse;
import com.example.cryptotracker.exception.DuplicateResourceException;
import com.example.cryptotracker.exception.ResourceInUseException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Coin;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.service.impl.CoinServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for CoinServiceImpl. They verify symbol normalization, duplicate
 * protection, sorted retrieval, updates, deletion and not-found behavior.
 */
@ExtendWith(MockitoExtension.class)
class CoinServiceTest {

    @Mock
    private CoinRepository coinRepository;

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private CoinServiceImpl coinService;

    /**
     * Verifies creation normalizes the symbol and saves the coin.
     */
    @Test
    void createNormalizesSymbolAndPersistsCoin() {
        when(coinRepository.existsById("BTC")).thenReturn(false);
        when(coinRepository.existsBySymbol("BTC")).thenReturn(false);
        when(coinRepository.save(any(Coin.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CoinResponse response = coinService.create(new CoinCreateRequest(" btc ", " Bitcoin ", " Large Cap "));

        assertThat(response.id()).isEqualTo("BTC");
        assertThat(response.symbol()).isEqualTo("BTC");
        assertThat(response.name()).isEqualTo("Bitcoin");
        assertThat(response.category()).isEqualTo("Large Cap");
    }

    /**
     * Verifies existing symbols are rejected.
     */
    @Test
    void createRejectsExistingSymbol() {
        when(coinRepository.existsById("ETH")).thenReturn(true);

        assertThatThrownBy(() -> coinService.create(new CoinCreateRequest("ETH", "Ethereum", "Layer 1")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("ETH");

        verify(coinRepository, never()).save(any(Coin.class));
    }

    /**
     * Verifies a database duplicate-key error becomes a domain conflict.
     */
    @Test
    void createTranslatesDuplicateKeyException() {
        when(coinRepository.existsById("SOL")).thenReturn(false);
        when(coinRepository.existsBySymbol("SOL")).thenReturn(false);
        when(coinRepository.save(any(Coin.class))).thenThrow(new DuplicateKeyException("duplicate"));

        assertThatThrownBy(() -> coinService.create(new CoinCreateRequest("SOL", "Solana", "Layer 1")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("SOL");
    }

    /**
     * Verifies that the repository's sorted list is mapped in order.
     */
    @Test
    void getAllReturnsCoinsInRepositoryOrder() {
        when(coinRepository.findAllByOrderBySymbolAsc()).thenReturn(List.of(
                coin("ADA", "Cardano"),
                coin("BTC", "Bitcoin")));

        List<CoinResponse> responses = coinService.getAll();

        assertThat(responses).extracting(CoinResponse::symbol).containsExactly("ADA", "BTC");
    }

    /**
     * Verifies lookup by symbol.
     */
    @Test
    void getByIdReturnsCoin() {
        when(coinRepository.findById("BTC")).thenReturn(Optional.of(coin("BTC", "Bitcoin")));

        CoinResponse response = coinService.getById("btc");

        assertThat(response.id()).isEqualTo("BTC");
        assertThat(response.name()).isEqualTo("Bitcoin");
    }

    /**
     * Verifies not-found behavior.
     */
    @Test
    void getByIdThrowsWhenCoinIsMissing() {
        when(coinRepository.findById("XRP")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coinService.getById("XRP"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("XRP");
    }

    /**
     * Verifies that update changes the editable fields.
     */
    @Test
    void updateChangesNameAndCategory() {
        Coin stored = coin("BTC", "Bitcoin");
        when(coinRepository.findById("BTC")).thenReturn(Optional.of(stored));
        when(coinRepository.save(any(Coin.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CoinResponse response = coinService.update(
                "BTC",
                new CoinUpdateRequest("Bitcoin Core", "Store of Value"));

        assertThat(response.name()).isEqualTo("Bitcoin Core");
        assertThat(response.category()).isEqualTo("Store of Value");
    }

    /**
     * Verifies deletion of a coin that has no dependent records.
     */
    @Test
    void deleteRemovesCoinWhenNoReferencesExist() {
        Coin stored = coin("ADA", "Cardano");
        when(coinRepository.findById("ADA")).thenReturn(Optional.of(stored));
        when(mongoTemplate.count(any(Query.class), anyString())).thenReturn(0L);

        coinService.delete("ADA");

        verify(coinRepository).delete(stored);
    }

    /**
     * Verifies that deletion is blocked when another collection references the
     * coin and that the dependent records are left untouched.
     *
     * @param collection referencing collection name
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "holdings",
            "prices",
            "price_history",
            "alerts",
            "transactions",
            "watchlists"
    })
    void deleteRejectsCoinReferencedByOtherCollections(String collection) {
        Coin stored = coin("BTC", "Bitcoin");
        when(coinRepository.findById("BTC")).thenReturn(Optional.of(stored));
        when(mongoTemplate.count(any(Query.class), anyString()))
                .thenAnswer(invocation -> collection.equals(invocation.getArgument(1)) ? 1L : 0L);

        assertThatThrownBy(() -> coinService.delete("BTC"))
                .isInstanceOf(ResourceInUseException.class)
                .hasMessageContaining("BTC")
                .hasMessageContaining(collection);

        verify(coinRepository, never()).delete(any(Coin.class));
    }

    /**
     * Verifies that deleting a missing coin reports not-found before any
     * reference checks run.
     */
    @Test
    void deleteThrowsWhenCoinIsMissing() {
        when(coinRepository.findById("XRP")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> coinService.delete("XRP"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("XRP");

        verify(coinRepository, never()).delete(any(Coin.class));
    }

    /**
     * Builds a coin for tests.
     *
     * @param symbol coin symbol
     * @param name   coin name
     * @return a coin document
     */
    private Coin coin(String symbol, String name) {
        return new Coin(symbol, name, "Layer 1");
    }
}
