package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the Holding document. They verify collection and id mapping,
 * the compound user/coin index, and the constructor and setter behavior used
 * by the holdings service.
 */
class HoldingTest {

    /**
     * Verifies the holdings collection mapping.
     */
    @Test
    void documentMapsToHoldingsCollection() {
        Document document = Holding.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("holdings");
    }

    /**
     * Verifies the compound user/coin index declaration.
     */
    @Test
    void compoundIndexCoversUserAndCoin() {
        CompoundIndex index = compoundIndex("user_coin_idx");

        assertThat(index.def()).contains("userId").contains("coinId");
    }

    /**
     * Verifies the compound user/buy-date index used by newest-first portfolio
     * reads.
     */
    @Test
    void compoundIndexCoversUserAndBuyDate() {
        CompoundIndex index = compoundIndex("user_buy_date_idx");

        assertThat(index.def()).contains("userId").contains("buyDate");
    }

    /**
     * Finds a declared compound index by name.
     *
     * @param name index name
     * @return matching compound index annotation
     */
    private CompoundIndex compoundIndex(String name) {
        CompoundIndex[] indexes = Holding.class.getAnnotationsByType(CompoundIndex.class);

        assertThat(indexes).isNotEmpty();
        return java.util.Arrays.stream(indexes)
                .filter(index -> index.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing compound index " + name));
    }

    /**
     * Verifies the MongoDB identifier mapping.
     */
    @Test
    void idFieldIsMappedAsDocumentIdentifier() throws Exception {
        Field idField = Holding.class.getDeclaredField("id");

        assertThat(idField.isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies constructor field assignment with decimal values.
     */
    @Test
    void constructorPopulatesAllFields() {
        LocalDate buyDate = LocalDate.of(2026, 2, 1);

        Holding holding = new Holding(
                "u1", "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), buyDate);

        assertThat(holding.getUserId()).isEqualTo("u1");
        assertThat(holding.getCoinId()).isEqualTo("BTC");
        assertThat(holding.getQuantity()).isEqualByComparingTo("0.5");
        assertThat(holding.getBuyPrice()).isEqualByComparingTo("45000");
        assertThat(holding.getBuyDate()).isEqualTo(buyDate);
    }

    /**
     * Verifies that setters update all mutable fields.
     */
    @Test
    void settersUpdateMutableFields() {
        Holding holding = new Holding();

        holding.setId("h1");
        holding.setUserId("u2");
        holding.setCoinId("ETH");
        holding.setQuantity(new BigDecimal("2.25"));
        holding.setBuyPrice(new BigDecimal("1800.50"));
        holding.setBuyDate(LocalDate.of(2026, 3, 1));

        assertThat(holding.getId()).isEqualTo("h1");
        assertThat(holding.getUserId()).isEqualTo("u2");
        assertThat(holding.getCoinId()).isEqualTo("ETH");
        assertThat(holding.getQuantity()).isEqualByComparingTo("2.25");
        assertThat(holding.getBuyPrice()).isEqualByComparingTo("1800.50");
        assertThat(holding.getBuyDate()).isEqualTo(LocalDate.of(2026, 3, 1));
    }
}
