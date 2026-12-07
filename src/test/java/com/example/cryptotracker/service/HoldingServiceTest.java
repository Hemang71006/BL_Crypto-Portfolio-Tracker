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
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cryptotracker.dto.request.HoldingCreateRequest;
import com.example.cryptotracker.dto.request.HoldingUpdateRequest;
import com.example.cryptotracker.dto.response.HoldingResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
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
     * Verifies that an owned holding can be updated.
     */
    @Test
    void updateChangesPurchaseDetails() {
        Holding stored = holding("h1", "u1", "BTC");
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findById("h1")).thenReturn(Optional.of(stored));
        when(coinRepository.existsById("ETH")).thenReturn(true);
        when(holdingRepository.save(any(Holding.class))).thenAnswer(invocation -> invocation.getArgument(0));

        HoldingResponse response = holdingService.update("u1", "h1",
                new HoldingUpdateRequest(
                        " eth ",
                        new BigDecimal("2.5"),
                        new BigDecimal("1800"),
                        LocalDate.of(2026, 4, 1)));

        assertThat(response.coinId()).isEqualTo("ETH");
        assertThat(response.quantity()).isEqualByComparingTo("2.5");
        assertThat(response.buyPrice()).isEqualByComparingTo("1800");
        assertThat(response.buyDate()).isEqualTo(LocalDate.of(2026, 4, 1));
    }

    /**
     * Verifies that updating a missing holding fails.
     */
    @Test
    void updateRejectsMissingHolding() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> holdingService.update("u1", "missing", updateRequest("BTC")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }

    /**
     * Verifies that a user cannot update another user's holding.
     */
    @Test
    void updateRejectsForeignHolding() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findById("h1"))
                .thenReturn(Optional.of(holding("h1", "u2", "BTC")));

        assertThatThrownBy(() -> holdingService.update("u1", "h1", updateRequest("BTC")))
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessageContaining("u1");

        verify(holdingRepository, never()).save(any(Holding.class));
    }

    /**
     * Verifies that an update to an unknown coin is rejected.
     */
    @Test
    void updateRejectsMissingCoin() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findById("h1"))
                .thenReturn(Optional.of(holding("h1", "u1", "BTC")));
        when(coinRepository.existsById("DOGE")).thenReturn(false);

        assertThatThrownBy(() -> holdingService.update("u1", "h1", updateRequest("DOGE")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("DOGE");
    }

    /**
     * Verifies that an owned holding can be deleted.
     */
    @Test
    void deleteRemovesOwnedHolding() {
        Holding stored = holding("h1", "u1", "BTC");
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findById("h1")).thenReturn(Optional.of(stored));

        holdingService.delete("u1", "h1");

        verify(holdingRepository).delete(stored);
    }

    /**
     * Verifies that a user cannot delete another user's holding.
     */
    @Test
    void deleteRejectsForeignHolding() {
        when(userRepository.existsById("u1")).thenReturn(true);
        when(holdingRepository.findById("h1"))
                .thenReturn(Optional.of(holding("h1", "u2", "BTC")));

        assertThatThrownBy(() -> holdingService.delete("u1", "h1"))
                .isInstanceOf(ForbiddenOperationException.class);

        verify(holdingRepository, never()).delete(any(Holding.class));
    }

    /**
     * Builds a valid holding update request.
     *
     * @param coinId coin symbol
     * @return update request
     */
    private HoldingUpdateRequest updateRequest(String coinId) {
        return new HoldingUpdateRequest(
                coinId, new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.of(2026, 2, 1));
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
