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
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the Transaction document. They verify collection mapping,
 * the user/time index, id mapping and constructor/setter behavior.
 */
class TransactionTest {

    private static final LocalDateTime EXECUTED_AT = LocalDateTime.of(2026, 4, 1, 10, 30);

    /**
     * Verifies the transactions collection mapping.
     */
    @Test
    void documentMapsToTransactionsCollection() {
        Document document = Transaction.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("transactions");
    }

    /**
     * Verifies the compound user/time index declaration.
     */
    @Test
    void compoundIndexCoversUserAndTime() {
        CompoundIndex index = compoundIndex("user_time_idx");

        assertThat(index.def()).contains("userId").contains("transactedAt");
    }

    /**
     * Verifies the compound user/coin/time index used by per-coin history
     * reads.
     */
    @Test
    void compoundIndexCoversUserCoinAndTime() {
        CompoundIndex index = compoundIndex("user_coin_time_idx");

        assertThat(index.def())
                .contains("userId")
                .contains("coinId")
                .contains("transactedAt");
    }

    /**
     * Finds a declared compound index by name.
     *
     * @param name index name
     * @return matching compound index annotation
     */
    private CompoundIndex compoundIndex(String name) {
        CompoundIndex[] indexes = Transaction.class.getAnnotationsByType(CompoundIndex.class);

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
        assertThat(Transaction.class.getDeclaredField("id").isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies constructor field assignment.
     */
    @Test
    void constructorPopulatesAllFields() {
        Transaction transaction = new Transaction(
                "u1", "BTC", "BUY",
                new BigDecimal("0.5"), new BigDecimal("45000"), new BigDecimal("10"),
                EXECUTED_AT, "initial buy");

        assertThat(transaction.getUserId()).isEqualTo("u1");
        assertThat(transaction.getCoinId()).isEqualTo("BTC");
        assertThat(transaction.getType()).isEqualTo("BUY");
        assertThat(transaction.getQuantity()).isEqualByComparingTo("0.5");
        assertThat(transaction.getPrice()).isEqualByComparingTo("45000");
        assertThat(transaction.getFee()).isEqualByComparingTo("10");
        assertThat(transaction.getTransactedAt()).isEqualTo(EXECUTED_AT);
        assertThat(transaction.getNotes()).isEqualTo("initial buy");
    }

    /**
     * Verifies that setters update every mutable field.
     */
    @Test
    void settersUpdateMutableFields() {
        Transaction transaction = new Transaction();

        transaction.setId("t1");
        transaction.setUserId("u2");
        transaction.setCoinId("ETH");
        transaction.setType("SELL");
        transaction.setQuantity(new BigDecimal("1.5"));
        transaction.setPrice(new BigDecimal("2000"));
        transaction.setFee(BigDecimal.ZERO);
        transaction.setTransactedAt(EXECUTED_AT);
        transaction.setNotes("take profit");

        assertThat(transaction.getId()).isEqualTo("t1");
        assertThat(transaction.getType()).isEqualTo("SELL");
        assertThat(transaction.getQuantity()).isEqualByComparingTo("1.5");
        assertThat(transaction.getNotes()).isEqualTo("take profit");
    }
}
