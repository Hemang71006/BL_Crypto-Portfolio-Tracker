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
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the alert response DTO. They verify exposed fields, trigger
 * state reporting and record semantics.
 */
class AlertResponseTest {

    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 3, 1, 8, 0);

    /**
     * Verifies that every alert field is exposed.
     */
    @Test
    void exposesAllFields() {
        AlertResponse response = response("a1", true, null);

        assertThat(response.id()).isEqualTo("a1");
        assertThat(response.userId()).isEqualTo("u1");
        assertThat(response.coinId()).isEqualTo("BTC");
        assertThat(response.targetPrice()).isEqualByComparingTo("70000");
        assertThat(response.condition()).isEqualTo("ABOVE");
        assertThat(response.active()).isTrue();
        assertThat(response.createdAt()).isEqualTo(CREATED_AT);
        assertThat(response.triggeredAt()).isNull();
    }

    /**
     * Verifies that a triggered alert reports its timestamp.
     */
    @Test
    void exposesTriggeredTimestamp() {
        LocalDateTime triggeredAt = LocalDateTime.of(2026, 4, 1, 9, 30);

        AlertResponse response = response("a1", false, triggeredAt);

        assertThat(response.active()).isFalse();
        assertThat(response.triggeredAt()).isEqualTo(triggeredAt);
    }

    /**
     * Verifies equality for identical responses.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        assertThat(response("a1", true, null)).isEqualTo(response("a1", true, null));
    }

    /**
     * Verifies the hashCode contract.
     */
    @Test
    void equalRecordsShareHashCode() {
        assertThat(response("a1", true, null).hashCode())
                .isEqualTo(response("a1", true, null).hashCode());
    }

    /**
     * Verifies the declared record components.
     */
    @Test
    void responseDeclaresExpectedComponents() {
        List<String> components = Arrays.stream(AlertResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactlyInAnyOrder(
                "id", "userId", "coinId", "targetPrice", "condition",
                "active", "createdAt", "triggeredAt");
    }

    /**
     * Builds an alert response.
     *
     * @param id          alert id
     * @param active      activation state
     * @param triggeredAt trigger timestamp
     * @return response DTO
     */
    private AlertResponse response(String id, boolean active, LocalDateTime triggeredAt) {
        return new AlertResponse(
                id,
                "u1",
                "BTC",
                new BigDecimal("70000"),
                "ABOVE",
                active,
                CREATED_AT,
                triggeredAt);
    }
}
