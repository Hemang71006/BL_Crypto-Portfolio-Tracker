package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the Watchlist document. They verify collection mapping, the
 * unique user index, id mapping and list/timestamp behavior.
 */
class WatchlistTest {

    /**
     * Verifies the watchlists collection mapping.
     */
    @Test
    void documentMapsToWatchlistsCollection() {
        Document document = Watchlist.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("watchlists");
    }

    /**
     * Verifies the unique user index declaration.
     */
    @Test
    void userIdHasUniqueIndex() throws Exception {
        Field userId = Watchlist.class.getDeclaredField("userId");
        Indexed indexed = userId.getAnnotation(Indexed.class);

        assertThat(indexed).isNotNull();
        assertThat(indexed.unique()).isTrue();
    }

    /**
     * Verifies the MongoDB identifier mapping.
     */
    @Test
    void idFieldIsMappedAsDocumentIdentifier() throws Exception {
        assertThat(Watchlist.class.getDeclaredField("id").isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies that a new watchlist starts empty with timestamps.
     */
    @Test
    void constructorCreatesEmptyWatchlist() {
        Watchlist watchlist = new Watchlist("u1");

        assertThat(watchlist.getUserId()).isEqualTo("u1");
        assertThat(watchlist.getCoinIds()).isEmpty();
        assertThat(watchlist.getCreatedAt()).isNotNull();
        assertThat(watchlist.getUpdatedAt()).isEqualTo(watchlist.getCreatedAt());
    }

    /**
     * Verifies that setters update every mutable field and null-safe lists.
     */
    @Test
    void settersUpdateMutableFields() {
        Watchlist watchlist = new Watchlist();
        LocalDateTime updatedAt = LocalDateTime.of(2026, 4, 1, 12, 0);

        watchlist.setId("w1");
        watchlist.setUserId("u2");
        watchlist.setCoinIds(List.of("BTC", "ETH"));
        watchlist.setCreatedAt(LocalDateTime.of(2026, 3, 1, 8, 0));
        watchlist.setUpdatedAt(updatedAt);

        assertThat(watchlist.getId()).isEqualTo("w1");
        assertThat(watchlist.getUserId()).isEqualTo("u2");
        assertThat(watchlist.getCoinIds()).containsExactly("BTC", "ETH");
        assertThat(watchlist.getUpdatedAt()).isEqualTo(updatedAt);

        watchlist.setCoinIds(null);
        assertThat(watchlist.getCoinIds()).isNotNull().isEmpty();
    }
}
