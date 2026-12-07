package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.model.Holding;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.HoldingRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.impl.PortfolioServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for PortfolioServiceImpl. They verify position aggregation,
 * market-price valuation, profit/loss percentages, missing-price fallback and
 * empty portfolios.
 */
@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private HoldingRepository holdingRepository;

    @Mock
    private CoinPriceRepository coinPriceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PortfolioServiceImpl portfolioService;

    /**
     * Verifies valuation of a single priced holding.
     */
    @Test
    void valuesSingleHoldingUsingMarketPrice() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserId("u1"))
                .thenReturn(List.of(holding("BTC", "0.5", "45000")));
        when(coinPriceRepository.findAllByOrderByCoinIdAsc())
                .thenReturn(List.of(price("BTC", "65000")));

        PortfolioResponse response = portfolioService.getPortfolio("u1");

        assertThat(response.totalInvested()).isEqualByComparingTo("22500");
        assertThat(response.currentValue()).isEqualByComparingTo("32500");
        assertThat(response.profitLoss()).isEqualByComparingTo("10000");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("44.44");
        assertThat(response.holdings()).hasSize(1);
    }

    /**
     * Verifies that multiple purchases of one coin are aggregated.
     */
    @Test
    void aggregatesMultiplePurchasesOfSameCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserId("u1")).thenReturn(List.of(
                holding("BTC", "1", "100"),
                holding("BTC", "2", "200")));
        when(coinPriceRepository.findAllByOrderByCoinIdAsc())
                .thenReturn(List.of(price("BTC", "150")));

        PortfolioResponse response = portfolioService.getPortfolio("u1");

        assertThat(response.holdings()).hasSize(1);
        PortfolioHoldingResponse position = response.holdings().get(0);
        assertThat(position.quantity()).isEqualByComparingTo("3");
        assertThat(position.investedAmount()).isEqualByComparingTo("500");
        assertThat(position.currentValue()).isEqualByComparingTo("450");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("-10.00");
    }

    /**
     * Verifies the fallback when a coin has no recorded price.
     */
    @Test
    void fallsBackToInvestedAmountWhenPriceIsMissing() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserId("u1"))
                .thenReturn(List.of(holding("DOGE", "10", "1")));
        when(coinPriceRepository.findAllByOrderByCoinIdAsc()).thenReturn(List.of());

        PortfolioResponse response = portfolioService.getPortfolio("u1");

        PortfolioHoldingResponse position = response.holdings().get(0);
        assertThat(position.priceAvailable()).isFalse();
        assertThat(position.currentValue()).isEqualByComparingTo("10");
        assertThat(position.profitLoss()).isEqualByComparingTo("0");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("0.00");
    }

    /**
     * Verifies a negative profit/loss percentage.
     */
    @Test
    void reportsNegativePercentageWhenPositionLosesValue() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserId("u1"))
                .thenReturn(List.of(holding("BTC", "1", "100")));
        when(coinPriceRepository.findAllByOrderByCoinIdAsc())
                .thenReturn(List.of(price("BTC", "80")));

        PortfolioResponse response = portfolioService.getPortfolio("u1");

        assertThat(response.profitLoss()).isEqualByComparingTo("-20");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("-20.00");
    }

    /**
     * Verifies totals across multiple coins and symbol ordering.
     */
    @Test
    void combinesMultipleCoinsInSymbolOrder() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserId("u1")).thenReturn(List.of(
                holding("BTC", "0.1", "40000"),
                holding("ADA", "10", "0.5")));
        when(coinPriceRepository.findAllByOrderByCoinIdAsc()).thenReturn(List.of(
                price("ADA", "1"),
                price("BTC", "65000")));

        PortfolioResponse response = portfolioService.getPortfolio("u1");

        assertThat(response.holdings()).extracting(PortfolioHoldingResponse::coinId)
                .containsExactly("ADA", "BTC");
        assertThat(response.totalInvested()).isEqualByComparingTo("4005");
        assertThat(response.currentValue()).isEqualByComparingTo("6510");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("62.55");
    }

    /**
     * Verifies an empty portfolio returns zero totals.
     */
    @Test
    void emptyPortfolioReturnsZeroTotals() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserId("u1")).thenReturn(List.of());

        PortfolioResponse response = portfolioService.getPortfolio("u1");

        assertThat(response.holdings()).isEmpty();
        assertThat(response.totalInvested()).isEqualByComparingTo("0");
        assertThat(response.currentValue()).isEqualByComparingTo("0");
        assertThat(response.profitLossPercentage()).isEqualByComparingTo("0.00");
    }

    /**
     * Verifies that a missing user is rejected.
     */
    @Test
    void missingUserIsRejected() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> portfolioService.getPortfolio("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Builds a holding for tests.
     *
     * @param coinId   coin symbol
     * @param quantity quantity
     * @param buyPrice buy price
     * @return holding document
     */
    private Holding holding(String coinId, String quantity, String buyPrice) {
        return new Holding(
                "u1", coinId, new BigDecimal(quantity), new BigDecimal(buyPrice),
                LocalDate.of(2026, 2, 1));
    }

    /**
     * Builds a price document for tests.
     *
     * @param coinId coin symbol
     * @param price  market price
     * @return price document
     */
    private CoinPrice price(String coinId, String price) {
        return new CoinPrice(coinId, new BigDecimal(price), "USD", "MANUAL");
    }
}
