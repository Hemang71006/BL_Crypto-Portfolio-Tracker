package com.example.cryptotracker.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.HoldingCreateRequest;
import com.example.cryptotracker.dto.response.HoldingResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Holding;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.HoldingRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.impl.HoldingServiceImpl;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for HoldingServiceImpl. They verify user and coin reference
 * validation, symbol normalization, persistence and per-user retrieval.
 */
@ExtendWith(MockitoExtension.class)
class HoldingServiceTest {

    @Mock
    private HoldingRepository holdingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CoinRepository coinRepository;

    @InjectMocks
    private HoldingServiceImpl holdingService;

    /**
     * Verifies successful creation for an existing user and coin.
     */
    @Test
    void createPersistsHoldingForExistingUserAndCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("BTC")).thenReturn(true);
        when(holdingRepository.save(any(Holding.class))).thenAnswer(invocation -> {
            Holding saved = invocation.getArgument(0);
            saved.setId("h1");
            return saved;
        });

        HoldingResponse response = holdingService.create("u1", request("btc"));

        assertThat(response.id()).isEqualTo("h1");
        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.quantity()).isEqualByComparingTo("0.5");
        assertThat(response.buyPrice()).isEqualByComparingTo("45000");
    }

    /**
     * Verifies that a missing user is rejected.
     */
    @Test
    void createRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> holdingService.create("missing", request("BTC")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");

        verify(holdingRepository, never()).save(any(Holding.class));
    }

    /**
     * Verifies that a missing coin is rejected.
     */
    @Test
    void createRejectsMissingCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> holdingService.create("u1", request("DOGE")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");

        verify(holdingRepository, never()).save(any(Holding.class));
    }

    /**
     * Verifies that the coin symbol is normalized before lookup and storage.
     */
    @Test
    void createNormalizesCoinSymbol() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(coinRepository.existsById("ETH")).thenReturn(true);
        when(holdingRepository.save(any(Holding.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HoldingResponse response = holdingService.create("u1", request(" eth "));

        assertThat(response.coinId()).isEqualTo("ETH");
        verify(coinRepository).existsById("ETH");
    }

    /**
     * Verifies mapping of a user's holdings.
     */
    @Test
    void getByUserIdReturnsMappedHoldings() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserIdOrderByBuyDateDesc("u1"))
                .thenReturn(List.of(holding("h1", "u1", "BTC")));

        List<HoldingResponse> responses = holdingService.getByUserId("u1");

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).coinId()).isEqualTo("BTC");
    }

    /**
     * Verifies that reads also require an existing user.
     */
    @Test
    void getByUserIdRejectsMissingUser() {
        when(userRepository.existsById("missing")).thenReturn(false);

        assertThatThrownBy(() -> holdingService.getByUserId("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Verifies that a user with no holdings receives an empty list.
     */
    @Test
    void getByUserIdReturnsEmptyListWhenNoHoldingsExist() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findByUserIdOrderByBuyDateDesc("u1")).thenReturn(List.of());

        assertThat(holdingService.getByUserId("u1")).isEmpty();
    }

    /**
     * Builds a valid holding request.
     *
     * @param coinId coin symbol
     * @return holding request
     */
    private HoldingCreateRequest request(String coinId) {
        return new HoldingCreateRequest(
                coinId,
                new BigDecimal("0.5"),
                new BigDecimal("45000"),
                LocalDate.of(2026, 2, 1));
    }

    /**
     * Builds a holding document for tests.
     *
     * @param id     holding id
     * @param userId user id
     * @param coinId coin id
     * @return holding document
     */
    private Holding holding(String id, String userId, String coinId) {
        Holding holding = new Holding(
                userId, coinId, new BigDecimal("0.5"), new BigDecimal("45000"),
                LocalDate.of(2026, 2, 1));
        holding.setId(id);
        return holding;
    }
}
