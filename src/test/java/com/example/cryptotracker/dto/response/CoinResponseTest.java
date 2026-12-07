package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the public coin response DTO. They verify field exposure,
 * value equality and the stable response contract used by clients.
 */
class CoinResponseTest {

    /**
     * Verifies that every coin field is exposed.
     */
    @Test
    void exposesAllFields() {
        CoinResponse response = new CoinResponse("BTC", "Bitcoin", "BTC", "Large Cap");

        assertThat(response.id()).isEqualTo("BTC");
        assertThat(response.name()).isEqualTo("Bitcoin");
        assertThat(response.symbol()).isEqualTo("BTC");
        assertThat(response.category()).isEqualTo("Large Cap");
    }

    /**
     * Verifies equality for identical values.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        CoinResponse first = new CoinResponse("BTC", "Bitcoin", "BTC", "Large Cap");
        CoinResponse second = new CoinResponse("BTC", "Bitcoin", "BTC", "Large Cap");

        assertThat(first).isEqualTo(second);
    }

    /**
     * Verifies inequality when a value changes.
     */
    @Test
    void recordsWithDifferentValuesAreNotEqual() {
        CoinResponse first = new CoinResponse("BTC", "Bitcoin", "BTC", "Large Cap");
        CoinResponse second = new CoinResponse("BTC", "Bitcoin", "BTC", "Mid Cap");

        assertThat(first).isNotEqualTo(second);
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        CoinResponse first = new CoinResponse("BTC", "Bitcoin", "BTC", "Large Cap");
        CoinResponse second = new CoinResponse("BTC", "Bitcoin", "BTC", "Large Cap");

        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    /**
     * Verifies the exact record component contract.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(CoinResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder("id", "name", "symbol", "category");
    }
}
