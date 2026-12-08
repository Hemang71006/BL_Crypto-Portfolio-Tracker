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
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document representing a user's price alert for a coin. An alert is
 * either ABOVE or BELOW a target price and is deactivated once triggered.
 */
@Document(collection = "alerts")
@CompoundIndex(name = "user_active_idx", def = "{'userId': 1, 'active': 1}")
public class Alert {

    @Id
    private String id;

    @Field("userId")
    private String userId;

    // Indexed so alert lookups by coin and coin-delete integrity checks stay
    // efficient as the alerts collection grows.
    @Indexed
    @Field("coinId")
    private String coinId;

    @Field("targetPrice")
    private BigDecimal targetPrice;

    @Field("condition")
    private String condition;

    @Field("active")
    private boolean active;

    @Field("createdAt")
    private LocalDateTime createdAt;

    @Field("triggeredAt")
    private LocalDateTime triggeredAt;

    /**
     * Creates an empty alert for Spring Data MongoDB.
     */
    public Alert() {
        // Required by the persistence framework.
    }

    /**
     * Creates an active alert for a coin.
     *
     * @param userId      owner user id
     * @param coinId      coin symbol
     * @param targetPrice price threshold
     * @param condition   ABOVE or BELOW
     */
    public Alert(String userId, String coinId, BigDecimal targetPrice, String condition) {
        this.userId = userId;
        this.coinId = coinId;
        this.targetPrice = targetPrice;
        this.condition = condition;
        this.active = true;
        this.createdAt = LocalDateTime.now();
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

    public BigDecimal getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(BigDecimal targetPrice) {
        this.targetPrice = targetPrice;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getTriggeredAt() {
        return triggeredAt;
    }

    public void setTriggeredAt(LocalDateTime triggeredAt) {
        this.triggeredAt = triggeredAt;
    }
}
