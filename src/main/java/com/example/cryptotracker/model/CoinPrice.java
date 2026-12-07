package com.example.cryptotracker.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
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
 * MongoDB document holding the latest known market price for one coin. Each
 * coin has exactly one price document, identified by the coin symbol, which
 * keeps valuations fast and avoids storing redundant history.
 */
@Document(collection = "prices")
public class CoinPrice {

    // The coin symbol is the natural identifier of a price document.
    @Id
    private String id;

    @Indexed(unique = true)
    @Field("coinId")
    private String coinId;

    @Field("price")
    private BigDecimal price;

    @Field("currency")
    private String currency;

    @Field("source")
    private String source;

    @Field("updatedAt")
    private LocalDateTime updatedAt;

    /**
     * Creates an empty price document for Spring Data MongoDB.
     */
    public CoinPrice() {
        // Required by the persistence framework.
    }

    /**
     * Creates a price document and keeps id and coin id synchronized.
     *
     * @param coinId   coin symbol
     * @param price    market price per unit
     * @param currency ISO currency code
     * @param source   origin of the price
     */
    public CoinPrice(String coinId, BigDecimal price, String currency, String source) {
        this.id = coinId;
        this.coinId = coinId;
        this.price = price;
        this.currency = currency;
        this.source = source;
        this.updatedAt = LocalDateTime.now();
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

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
