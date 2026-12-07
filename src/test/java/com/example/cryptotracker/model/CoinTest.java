package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the Coin MongoDB document. They verify collection and id
 * mapping, the unique symbol index and the constructor/setter behavior used by
 * the coin master service.
 */
class CoinTest {

    /**
     * Verifies the MongoDB collection name.
     */
    @Test
    void documentMapsToCoinsCollection() {
        Document document = Coin.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("coins");
    }

    /**
     * Verifies that the id field is the document identifier.
     */
    @Test
    void idFieldIsMappedAsDocumentIdentifier() throws Exception {
        Field idField = Coin.class.getDeclaredField("id");

        assertThat(idField.isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies that symbol carries a unique index.
     */
    @Test
    void symbolFieldHasUniqueIndex() throws Exception {
        var symbolField = Coin.class.getDeclaredField("symbol");
        Indexed indexed = symbolField.getAnnotation(Indexed.class);

        assertThat(indexed).isNotNull();
        assertThat(indexed.unique()).isTrue();
    }

    /**
     * Verifies that the constructor keeps id and symbol synchronized.
     */
    @Test
    void constructorSynchronizesIdAndSymbol() {
        Coin coin = new Coin("BTC", "Bitcoin", "Large Cap");

        assertThat(coin.getId()).isEqualTo("BTC");
        assertThat(coin.getSymbol()).isEqualTo("BTC");
        assertThat(coin.getName()).isEqualTo("Bitcoin");
        assertThat(coin.getCategory()).isEqualTo("Large Cap");
    }

    /**
     * Verifies that setters update every mutable field.
     */
    @Test
    void settersUpdateMutableFields() {
        Coin coin = new Coin();

        coin.setId("ETH");
        coin.setSymbol("ETH");
        coin.setName("Ethereum");
        coin.setCategory("Smart Contract");

        assertThat(coin.getId()).isEqualTo("ETH");
        assertThat(coin.getSymbol()).isEqualTo("ETH");
        assertThat(coin.getName()).isEqualTo("Ethereum");
        assertThat(coin.getCategory()).isEqualTo("Smart Contract");
    }
}
