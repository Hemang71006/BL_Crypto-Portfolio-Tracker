package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.PriceUpsertRequest;
import com.example.cryptotracker.dto.response.PriceHistoryResponse;
import com.example.cryptotracker.dto.response.PriceResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.model.PriceHistory;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.PriceHistoryRepository;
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

    @Mock
    private PriceHistoryRepository priceHistoryRepository;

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

    /**
     * Verifies that full history is mapped and returned newest first.
     */
    @Test
    void getHistoryReturnsSamplesForExistingCoin() {
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(priceHistoryRepository.findByCoinIdOrderByRecordedAtDesc("BTC"))
                .thenReturn(List.of(history("BTC", "2026-03-01T00:00:00", "45500")));

        List<PriceHistoryResponse> response = priceService.getHistory("btc", null, null);

        assertThat(response).hasSize(1);
        assertThat(response.get(0).coinId()).isEqualTo("BTC");
        assertThat(response.get(0).price()).isEqualByComparingTo("45500");
    }

    /**
     * Verifies that a bounded query delegates to the range repository method.
     */
    @Test
    void getHistoryUsesInclusiveRangeWhenBoundsAreSupplied() {
        LocalDateTime from = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 2, 1, 0, 0);
        when(coinRepository.existsById("ETH")).thenReturn(true);
        when(priceHistoryRepository
                .findByCoinIdAndRecordedAtGreaterThanEqualAndRecordedAtLessThanEqualOrderByRecordedAtAsc(
                        "ETH", from, to))
                .thenReturn(List.of(history("ETH", "2026-01-01T00:00:00", "2250")));

        assertThat(priceService.getHistory("ETH", from, to))
                .singleElement()
                .extracting(PriceHistoryResponse::price)
                .satisfies(price -> assertThat(price).isEqualByComparingTo("2250.00"));
    }

    /**
     * Verifies that an inverted range is rejected.
     */
    @Test
    void getHistoryRejectsInvertedRange() {
        LocalDateTime from = LocalDateTime.of(2026, 3, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 1, 1, 0, 0);

        assertThatThrownBy(() -> priceService.getHistory("BTC", from, to))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("'from' must not be after 'to'");
    }

    /**
     * Verifies that supplying only one bound is rejected.
     */
    @Test
    void getHistoryRejectsPartialRange() {
        assertThatThrownBy(() -> priceService.getHistory(
                "BTC", LocalDateTime.of(2026, 1, 1, 0, 0), null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Both 'from' and 'to'");
    }

    /**
     * Verifies that history for an unknown coin reports not-found.
     */
    @Test
    void getHistoryRejectsUnknownCoin() {
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> priceService.getHistory("DOGE", null, null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");
    }

    /**
     * Builds a historical price sample for tests.
     *
     * @param coinId     coin symbol
     * @param recordedAt ISO timestamp
     * @param price      price text
     * @return historical sample
     */
    private PriceHistory history(String coinId, String recordedAt, String price) {
        return new PriceHistory(
                coinId,
                new BigDecimal(price),
                "USD",
                LocalDateTime.parse(recordedAt),
                "SEED");
    }
}
