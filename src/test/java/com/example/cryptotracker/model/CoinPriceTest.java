package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the CoinPrice document. They verify collection mapping, the
 * unique coin index, constructor behavior and timestamp maintenance.
 */
class CoinPriceTest {

    /**
     * Verifies the prices collection mapping.
     */
    @Test
    void documentMapsToPricesCollection() {
        Document document = CoinPrice.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("prices");
    }

    /**
     * Verifies the unique coin index declaration.
     */
    @Test
    void coinIdHasUniqueIndex() throws Exception {
        Field coinId = CoinPrice.class.getDeclaredField("coinId");
        Indexed indexed = coinId.getAnnotation(Indexed.class);

        assertThat(indexed).isNotNull();
        assertThat(indexed.unique()).isTrue();
    }

    /**
     * Verifies the document identifier mapping.
     */
    @Test
    void idFieldIsMappedAsDocumentIdentifier() throws Exception {
        assertThat(CoinPrice.class.getDeclaredField("id").isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies that the constructor sets values and an update timestamp.
     */
    @Test
    void constructorPopulatesFieldsAndTimestamp() {
        CoinPrice price = new CoinPrice("BTC", new BigDecimal("65000"), "usd", "manual");

        assertThat(price.getId()).isEqualTo("BTC");
        assertThat(price.getCoinId()).isEqualTo("BTC");
        assertThat(price.getPrice()).isEqualByComparingTo("65000");
        assertThat(price.getCurrency()).isEqualTo("usd");
        assertThat(price.getSource()).isEqualTo("manual");
        assertThat(price.getUpdatedAt()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    /**
     * Verifies that setters update every mutable field.
     */
    @Test
    void settersUpdateMutableFields() {
        CoinPrice price = new CoinPrice();
        LocalDateTime updatedAt = LocalDateTime.of(2026, 4, 1, 10, 15);

        price.setId("ETH");
        price.setCoinId("ETH");
        price.setPrice(new BigDecimal("3100.25"));
        price.setCurrency("USD");
        price.setSource("MANUAL");
        price.setUpdatedAt(updatedAt);

        assertThat(price.getId()).isEqualTo("ETH");
        assertThat(price.getPrice()).isEqualByComparingTo("3100.25");
        assertThat(price.getCurrency()).isEqualTo("USD");
        assertThat(price.getSource()).isEqualTo("MANUAL");
        assertThat(price.getUpdatedAt()).isEqualTo(updatedAt);
    }
}
