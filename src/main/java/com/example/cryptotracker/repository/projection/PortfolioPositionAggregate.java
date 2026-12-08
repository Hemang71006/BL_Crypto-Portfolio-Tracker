package com.example.cryptotracker.repository.projection;

import java.math.BigDecimal;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Read-only result of the MongoDB aggregation that groups a user's holdings by
 * coin. It is never persisted; it only carries the summed quantity and summed
 * invested amount produced by the database pipeline.
 */
public class PortfolioPositionAggregate {

    private String coinId;
    private BigDecimal quantity;
    private BigDecimal invested;

    /**
     * Creates an empty aggregate for Spring Data materialization.
     */
    public PortfolioPositionAggregate() {
        // Required by the mapping framework.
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

    public BigDecimal getInvested() {
        return invested;
    }

    public void setInvested(BigDecimal invested) {
        this.invested = invested;
    }
}
