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
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document representing an immutable buy or sell entry in a user's
 * trading ledger. Transactions keep the executed quantity, price, fee and time
 * so portfolio activity can be audited independently of current holdings.
 */
@Document(collection = "transactions")
@CompoundIndex(name = "user_time_idx", def = "{'userId': 1, 'transactedAt': -1}")
@CompoundIndex(
        name = "user_coin_time_idx",
        def = "{'userId': 1, 'coinId': 1, 'transactedAt': -1}")
public class Transaction {

    @Id
    private String id;

    @Field("userId")
    private String userId;

    // Indexed for per-coin history and referential integrity checks.
    @Indexed
    @Field("coinId")
    private String coinId;

    @Field("type")
    private String type;

    @Field("quantity")
    private BigDecimal quantity;

    @Field("price")
    private BigDecimal price;

    @Field("fee")
    private BigDecimal fee;

    @Field("transactedAt")
    private LocalDateTime transactedAt;

    @Field("notes")
    private String notes;

    /**
     * Creates an empty transaction for Spring Data MongoDB.
     */
    public Transaction() {
        // Required by the persistence framework.
    }

    /**
     * Creates a ledger entry.
     *
     * @param userId       owner user id
     * @param coinId       coin symbol
     * @param type         BUY or SELL
     * @param quantity     executed quantity
     * @param price        execution price
     * @param fee          transaction fee
     * @param transactedAt execution time
     * @param notes        optional note
     */
    public Transaction(
            String userId,
            String coinId,
            String type,
            BigDecimal quantity,
            BigDecimal price,
            BigDecimal fee,
            LocalDateTime transactedAt,
            String notes) {
        this.userId = userId;
        this.coinId = coinId;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.fee = fee;
        this.transactedAt = transactedAt;
        this.notes = notes;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public LocalDateTime getTransactedAt() {
        return transactedAt;
    }

    public void setTransactedAt(LocalDateTime transactedAt) {
        this.transactedAt = transactedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
