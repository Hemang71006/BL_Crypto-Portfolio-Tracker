package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the transaction response DTO. They verify exposed fields,
 * gross value reporting and record semantics.
 */
class TransactionResponseTest {

    private static final LocalDateTime EXECUTED_AT = LocalDateTime.of(2026, 4, 1, 10, 30);

    /**
     * Verifies that every ledger field is exposed.
     */
    @Test
    void exposesAllFields() {
        TransactionResponse response = response("t1", "BUY");

        assertThat(response.id()).isEqualTo("t1");
        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.type()).isEqualTo("BUY");
        assertThat(response.quantity()).isEqualByComparingTo("0.5");
        assertThat(response.price()).isEqualByComparingTo("45000");
        assertThat(response.fee()).isEqualByComparingTo("10");
        assertThat(response.totalValue()).isEqualByComparingTo("22510");
        assertThat(response.transactedAt()).isEqualTo(EXECUTED_AT);
        assertThat(response.notes()).isEqualTo("initial buy");
    }

    /**
     * Verifies equality for identical transactions.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response("t1", "BUY")).isEqualTo(response("t1", "BUY"));
    }

    /**
     * Verifies inequality when the direction changes.
     */
    @Test
    void recordsWithDifferentTypesAreNotEqual() {
        assertThat(response("t1", "BUY")).isNotEqualTo(response("t1", "SELL"));
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response("t1", "BUY").hashCode()).isEqualTo(response("t1", "BUY").hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(TransactionResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder(
                "id", "userId", "coinId", "type", "quantity", "price",
                "fee", "totalValue", "transactedAt", "notes");
    }

    /**
     * Builds a transaction response.
     *
     * @param id   transaction id
     * @param type BUY or SELL
     * @return response DTO
     */
    private TransactionResponse response(String id, String type) {
        return new TransactionResponse(
                id,
                "u1",
                "BTC",
                type,
                new BigDecimal("0.5"),
                new BigDecimal("45000"),
                new BigDecimal("10"),
                new BigDecimal("22510"),
                EXECUTED_AT,
                "initial buy");
    }
}
