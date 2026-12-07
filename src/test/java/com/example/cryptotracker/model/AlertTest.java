package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the Alert document. They verify collection mapping, the
 * user/active index, id mapping and constructor/setter behavior.
 */
class AlertTest {

    /**
     * Verifies the alerts collection mapping.
     */
    @Test
    void documentMapsToAlertsCollection() {
        Document document = Alert.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("alerts");
    }

    /**
     * Verifies the compound user/active index declaration.
     */
    @Test
    void compoundIndexCoversUserAndActive() {
        CompoundIndex index = Alert.class.getAnnotation(CompoundIndex.class);

        assertThat(index).isNotNull();
        assertThat(index.name()).isEqualTo("user_active_idx");
        assertThat(index.def()).contains("userId").contains("active");
    }

    /**
     * Verifies the MongoDB identifier mapping.
     */
    @Test
    void idFieldIsMappedAsDocumentIdentifier() throws Exception {
        assertThat(Alert.class.getDeclaredField("id").isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies that a new alert starts active with a creation timestamp.
     */
    @Test
    void constructorCreatesActiveAlert() {
        Alert alert = new Alert("u1", "BTC", new BigDecimal("70000"), "ABOVE");

        assertThat(alert.getUserId()).isEqualTo("u1");
        assertThat(alert.getCoinId()).isEqualTo("BTC");
        assertThat(alert.getTargetPrice()).isEqualByComparingTo("70000");
        assertThat(alert.getCondition()).isEqualTo("ABOVE");
        assertThat(alert.isActive()).isTrue();
        assertThat(alert.getCreatedAt()).isNotNull();
        assertThat(alert.getTriggeredAt()).isNull();
    }

    /**
     * Verifies that setters update every mutable field.
     */
    @Test
    void settersUpdateMutableFields() {
        Alert alert = new Alert();
        LocalDateTime triggeredAt = LocalDateTime.of(2026, 4, 1, 9, 30);

        alert.setId("a1");
        alert.setUserId("u2");
        alert.setCoinId("ETH");
        alert.setTargetPrice(new BigDecimal("2500"));
        alert.setCondition("BELOW");
        alert.setActive(false);
        alert.setCreatedAt(LocalDateTime.of(2026, 3, 1, 8, 0));
        alert.setTriggeredAt(triggeredAt);

        assertThat(alert.getId()).isEqualTo("a1");
        assertThat(alert.getUserId()).isEqualTo("u2");
        assertThat(alert.getCondition()).isEqualTo("BELOW");
        assertThat(alert.isActive()).isFalse();
        assertThat(alert.getTriggeredAt()).isEqualTo(triggeredAt);
    }
}
