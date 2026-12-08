package com.example.cryptotracker.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.Holding;
import com.example.cryptotracker.repository.projection.PortfolioPositionAggregate;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "holdings" collection. It provides
 * CRUD operations and derived per-user queries used by the holdings and
 * portfolio features.
 */
public interface HoldingRepository extends MongoRepository<Holding, String> {

    /**
     * Returns all holdings for one user.
     *
     * @param userId owner user id
     * @return matching holdings
     */
    List<Holding> findByUserId(String userId);

    /**
     * Returns holdings for a user ordered by newest purchase first.
     *
     * @param userId owner user id
     * @return sorted holdings
     */
    List<Holding> findByUserIdOrderByBuyDateDesc(String userId);

    /**
     * Groups a user's holdings by coin inside MongoDB. The database performs
     * the matching, grouping and sum operations so the service no longer loads
     * every raw holding into memory for aggregation.
     *
     * @param userId owner user id
     * @return one summed position per coin ordered by symbol
     */
    @Aggregation(pipeline = {
            "{ $match: { userId: ?0 } }",
            "{ $group: { _id: '$coinId',"
                    + " quantity: { $sum: { $toDecimal: '$quantity' } },"
                    + " invested: { $sum: { $multiply: ["
                    + "{ $toDecimal: '$quantity' }, { $toDecimal: '$buyPrice' }] } } } }",
            "{ $project: { _id: 0, coinId: '$_id', quantity: 1, invested: 1 } }",
            "{ $sort: { coinId: 1 } }"
    })
    List<PortfolioPositionAggregate> aggregatePositionsByUserId(String userId);
}
