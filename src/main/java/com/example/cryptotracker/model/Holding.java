package com.example.cryptotracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document representing one cryptocurrency purchase in the
 * "holdings" collection. Multiple purchases of the same coin are allowed, so
 * each holding has its own quantity, buy price and buy date. The compound
 * index supports efficient per-user and per-coin queries.
 */
@Document(collection = "holdings")
@CompoundIndex(name = "user_coin_idx", def = "{'userId': 1, 'coinId': 1}")
@CompoundIndex(name = "user_buy_date_idx", def = "{'userId': 1, 'buyDate': -1}")
public class Holding {

    @Id
    private String id;

    @Field("userId")
    private String userId;

    // Indexed for referential integrity checks when a coin is deleted.
    @Indexed
    @Field("coinId")
    private String coinId;

    @Field("quantity")
    private BigDecimal quantity;

    @Field("buyPrice")
    private BigDecimal buyPrice;

    @Field("buyDate")
    private LocalDate buyDate;

    /**
     * Creates an empty holding for Spring Data MongoDB materialization.
     */
    public Holding() {
        // Required by the persistence framework.
    }

    /**
     * Creates a holding with all business values.
     *
     * @param userId   owner user id
     * @param coinId   purchased coin symbol
     * @param quantity purchased quantity
     * @param buyPrice price paid per unit
     * @param buyDate  purchase date
     */
    public Holding(String userId, String coinId, BigDecimal quantity, BigDecimal buyPrice, LocalDate buyDate) {
        this.userId = userId;
        this.coinId = coinId;
        this.quantity = quantity;
        this.buyPrice = buyPrice;
        this.buyDate = buyDate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCoinId() {
        return coinId;
    }

    public void setCoinId(String coinId) {
        this.coinId = coinId;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(BigDecimal buyPrice) {
        this.buyPrice = buyPrice;
    }

    public LocalDate getBuyDate() {
        return buyDate;
    }

    public void setBuyDate(LocalDate buyDate) {
        this.buyDate = buyDate;
    }
}
