package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the watchlist response DTO. They verify exposed fields, coin
 * ordering and record semantics.
 */
class WatchlistResponseTest {

    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 3, 1, 8, 0);
    private static final LocalDateTime UPDATED_AT = LocalDateTime.of(2026, 4, 1, 9, 0);

    /**
     * Verifies that every watchlist field is exposed.
     */
    @Test
    void exposesAllFields() {
        WatchlistResponse response = response();

        assertThat(response.id()).isEqualTo("w1");
        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.coinIds()).containsExactly("BTC", "ETH");
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        assertThat(response.updatedAt()).isEqualTo(UPDATED_AT);
    }

    /**
     * Verifies equality for identical responses.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response()).isEqualTo(response());
    }

    /**
     * Verifies inequality when the coin list changes.
     */
    @Test
    void recordsWithDifferentCoinsAreNotEqual() {
        WatchlistResponse other = new WatchlistResponse(
                "w1", "u1", List.of("BTC"), CREATED_AT, UPDATED_AT);

        assertThat(response()).isNotEqualTo(other);
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response().hashCode()).isEqualTo(response().hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(WatchlistResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components)
                .containsExactlyInAnyOrder("id", "userId", "coinIds", "createdAt", "updatedAt");
    }

    /**
     * Builds a watchlist response.
     *
     * @return response DTO
     */
    private WatchlistResponse response() {
        return new WatchlistResponse(
                "w1", "u1", List.of("BTC", "ETH"), CREATED_AT, UPDATED_AT);
    }
}
