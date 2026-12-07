package com.example.cryptotracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document representing a supported cryptocurrency in the "coins"
 * collection. The coin symbol is used as the document id, and a unique index
 * on the symbol prevents duplicate master records.
 */
@Document(collection = "coins")
public class Coin {

    // The symbol (for example BTC) is the natural identifier for a coin.
    @Id
    private String id;

    @Field("name")
    private String name;

    // The unique index protects the master list from duplicate symbols.
    @Indexed(unique = true)
    @Field("symbol")
    private String symbol;

    @Field("category")
    private String category;

    /**
     * Creates an empty coin for Spring Data MongoDB materialization.
     */
    public Coin() {
        // Required by the persistence framework.
    }

    /**
     * Creates a coin and keeps the id and symbol synchronized.
     *
     * @param symbol   coin symbol such as BTC
     * @param name     coin display name
     * @param category optional market category
     */
    public Coin(String symbol, String name, String category) {
        this.id = symbol;
        this.symbol = symbol;
        this.name = name;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
