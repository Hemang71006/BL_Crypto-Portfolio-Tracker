package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the holding response DTO. They verify field exposure, record
 * value semantics and the exact API response contract.
 */
class HoldingResponseTest {

    /**
     * Verifies that every holding field is exposed.
     */
    @Test
    void exposesAllFields() {
        LocalDate buyDate = LocalDate.of(2026, 2, 1);
        HoldingResponse response = new HoldingResponse(
                "h1", "u1", "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), buyDate);

        assertThat(response.id()).isEqualTo("h1");
        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.quantity()).isEqualByComparingTo("0.5");
        assertThat(response.buyPrice()).isEqualByComparingTo("45000");
        assertThat(response.buyDate()).isEqualTo(buyDate);
    }

    /**
     * Verifies equality for identical values.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        HoldingResponse first = response("h1", "u1", "BTC", "0.5", "45000");
        HoldingResponse second = response("h1", "u1", "BTC", "0.5", "45000");

        assertThat(first).isEqualTo(second);
    }

    /**
     * Verifies inequality when a value changes.
     */
    @Test
    void recordsWithDifferentValuesAreNotEqual() {
        HoldingResponse first = response("h1", "u1", "BTC", "0.5", "45000");
        HoldingResponse second = response("h1", "u1", "BTC", "0.6", "45000");

        assertThat(first).isNotEqualTo(second);
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        HoldingResponse first = response("h1", "u1", "BTC", "0.5", "45000");
        HoldingResponse second = response("h1", "u1", "BTC", "0.5", "45000");

        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    /**
     * Verifies the expected record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(HoldingResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components)
                .containsExactlyInAnyOrder("id", "userId", "coinId", "quantity", "buyPrice", "buyDate");
    }

    /**
     * Builds a holding response for tests.
     *
     * @param id       holding id
     * @param userId   user id
     * @param coinId   coin id
     * @param quantity quantity
     * @param buyPrice buy price
     * @return response DTO
     */
    private HoldingResponse response(
            String id, String userId, String coinId, String quantity, String buyPrice) {
        return new HoldingResponse(
                id, userId, coinId,
                new BigDecimal(quantity), new BigDecimal(buyPrice), LocalDate.of(2026, 2, 1));
    }
}
