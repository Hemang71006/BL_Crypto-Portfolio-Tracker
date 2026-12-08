package com.example.cryptotracker.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Watchlist
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document representing a user's watchlist of coins they follow but
 * may not own. Each user has at most one watchlist, enforced by a unique index
 * on the user id.
 */
@Document(collection = "watchlists")
public class Watchlist {

    @Id
    private String id;

    @Indexed(unique = true)
    @Field("userId")
    private String userId;

    @Field("coinIds")
    @Indexed
    private List<String> coinIds = new ArrayList<>();

    @Field("createdAt")
    private LocalDateTime createdAt;

    @Field("updatedAt")
    private LocalDateTime updatedAt;

    /**
     * Creates an empty watchlist for Spring Data MongoDB.
     */
    public Watchlist() {
        // Required by the persistence framework.
    }

    /**
     * Creates an empty watchlist for a user.
     *
     * @param userId owner user id
     */
    public Watchlist(String userId) {
        this.userId = userId;
        this.coinIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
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

    public List<String> getCoinIds() {
        return coinIds;
    }

    public void setCoinIds(List<String> coinIds) {
        this.coinIds = coinIds == null ? new ArrayList<>() : coinIds;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
