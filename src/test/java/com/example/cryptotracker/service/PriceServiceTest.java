package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.service.impl.PriceServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for PriceServiceImpl. They verify coin validation, symbol and
 * currency normalization, upsert behavior and sorted retrieval.
 */
@ExtendWith(MockitoExtension.class)
class PriceServiceTest {

    @Mock
    private CoinPriceRepository coinPriceRepository;

    @Mock
    private CoinRepository coinRepository;

    @InjectMocks
    private PriceServiceImpl priceService;

    /**
     * Verifies that a new price is created with normalized values.
     */
    @Test
    void upsertCreatesPriceForExistingCoin() {
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(coinPriceRepository.findByCoinId("BTC")).thenReturn(Optional.empty());
        when(coinPriceRepository.save(any(CoinPrice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PriceResponse response = priceService.upsert(
                " btc ", new PriceUpsertRequest(new BigDecimal("65000"), "usd", " manual "));

        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.price()).isEqualByComparingTo("65000");
        assertThat(response.currency()).isEqualTo("USD");
        assertThat(response.source()).isEqualTo("MANUAL");
    }

    /**
     * Verifies that an existing price is updated instead of duplicated.
     */
    @Test
    void upsertUpdatesExistingPrice() {
        CoinPrice existing = new CoinPrice("BTC", new BigDecimal("64000"), "USD", "MANUAL");
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(coinPriceRepository.findByCoinId("BTC")).thenReturn(Optional.of(existing));
        when(coinPriceRepository.save(any(CoinPrice.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PriceResponse response = priceService.upsert(
                "BTC", new PriceUpsertRequest(new BigDecimal("65000"), "USD", null));

        assertThat(response.price()).isEqualByComparingTo("65000");
        assertThat(response.source()).isEqualTo("MANUAL");
        verify(coinPriceRepository).save(existing);
    }

    /**
     * Verifies that prices for unknown coins are rejected.
     */
    @Test
    void upsertRejectsUnknownCoin() {
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> priceService.upsert(
                "DOGE", new PriceUpsertRequest(new BigDecimal("1"), "USD", "MANUAL")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");

        verify(coinPriceRepository, never()).save(any(CoinPrice.class));
    }

    /**
     * Verifies retrieval of an existing price.
     */
    @Test
    void getByCoinIdReturnsPrice() {
        when(coinPriceRepository.findByCoinId("ETH"))
                .thenReturn(Optional.of(new CoinPrice("ETH", new BigDecimal("3100"), "USD", "MANUAL")));

        assertThat(priceService.getByCoinId("eth").price()).isEqualByComparingTo("3100");
    }

    /**
     * Verifies not-found behavior for prices.
     */
    @Test
    void getByCoinIdThrowsWhenPriceIsMissing() {
        when(coinPriceRepository.findByCoinId("SOL")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> priceService.getByCoinId("SOL"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("SOL");
    }

    /**
     * Verifies sorted mapping of all prices.
     */
    @Test
    void getAllReturnsPricesInRepositoryOrder() {
        when(coinPriceRepository.findAllByOrderByCoinIdAsc()).thenReturn(List.of(
                new CoinPrice("ADA", new BigDecimal("0.6"), "USD", "MANUAL"),
                new CoinPrice("BTC", new BigDecimal("65000"), "USD", "MANUAL")));

        assertThat(priceService.getAll())
                .extracting(PriceResponse::coinId)
                .containsExactly("ADA", "BTC");
    }

    /**
     * Verifies that an empty price list is returned unchanged.
     */
    @Test
    void getAllReturnsEmptyListWhenNoPricesExist() {
        when(coinPriceRepository.findAllByOrderByCoinIdAsc()).thenReturn(List.of());

        assertThat(priceService.getAll()).isEmpty();
    }
}
