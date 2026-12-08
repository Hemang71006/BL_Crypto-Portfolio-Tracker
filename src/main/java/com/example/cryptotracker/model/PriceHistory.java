package com.example.cryptotracker.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document that stores one historical price sample for a coin in the
 * separate "price_history" collection. The compound index on coin symbol and
 * timestamp supports chronological queries and prevents the same coin from
 * storing two samples for the same instant.
 */
@Document(collection = "price_history")
@CompoundIndex(
        name = "coin_recorded_idx",
        def = "{'coinId': 1, 'recordedAt': -1}",
        unique = true)
public class PriceHistory {

    // MongoDB generates the identifier for each historical sample.
    @Id
    private String id;

    // Coin references are indexed because history is always read per coin.
    @Indexed
    @Field("coinId")
    private String coinId;

    @Field("price")
    private BigDecimal price;

    @Field("currency")
    private String currency;

    @Field("recordedAt")
    private LocalDateTime recordedAt;

    @Field("source")
    private String source;

    /**
     * Creates an empty document for Spring Data MongoDB materialization.
     */
    public PriceHistory() {
        // Required by the persistence framework.
    }

    /**
     * Creates a fully populated historical price sample.
     *
     * @param coinId     coin symbol
     * @param price      market price per unit
     * @param currency   ISO currency code
     * @param recordedAt instant the price was observed
     * @param source     origin of the sample
     */
    public PriceHistory(
            String coinId,
            BigDecimal price,
            String currency,
            LocalDateTime recordedAt,
            String source) {
        this.coinId = coinId;
        this.price = price;
        this.currency = currency;
        this.recordedAt = recordedAt;
        this.source = source;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCoinId() {
        return coinId;
    }

    public void setCoinId(String coinId) {
        this.coinId = coinId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
