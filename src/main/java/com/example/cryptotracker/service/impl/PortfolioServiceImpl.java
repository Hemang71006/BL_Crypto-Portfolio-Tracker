package com.example.cryptotracker.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.response.PortfolioHoldingResponse;
import com.example.cryptotracker.dto.response.PortfolioResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.model.Holding;
import com.example.cryptotracker.repository.CoinPriceRepository;
import com.example.cryptotracker.repository.HoldingRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.PortfolioService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Portfolio Valuation
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of portfolio valuation. Holdings are aggregated per coin,
 * valued with the latest recorded price when available, and reported with
 * absolute and percentage profit or loss. Coins without a price fall back to
 * their average buy price so the portfolio total stays stable.
 */
@Service
public class PortfolioServiceImpl implements PortfolioService {

    private static final int MONEY_SCALE = 8;
    private static final int PERCENT_SCALE = 2;

    private final HoldingRepository holdingRepository;
    private final CoinPriceRepository coinPriceRepository;
    private final UserRepository userRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param holdingRepository   MongoDB holding repository
     * @param coinPriceRepository MongoDB price repository
     * @param userRepository      MongoDB user repository
     */
    public PortfolioServiceImpl(
            HoldingRepository holdingRepository,
            CoinPriceRepository coinPriceRepository,
            UserRepository userRepository) {
        this.holdingRepository = holdingRepository;
        this.coinPriceRepository = coinPriceRepository;
        this.userRepository = userRepository;
    }

    /**
     * Builds the valuation snapshot for one user.
     *
     * @param userId owner user id
     * @return portfolio valuation
     */
    @Override
    public PortfolioResponse getPortfolio(String userId) {
        requireUser(userId);

        List<Holding> holdings = holdingRepository.findByUserId(userId);
        Map<String, BigDecimal> prices = latestPrices();

        Map<String, AggregatedPosition> positions = new TreeMap<>();
        for (Holding holding : holdings) {
            positions.merge(
                    holding.getCoinId(),
                    AggregatedPosition.from(holding),
                    AggregatedPosition::combine);
        }

        List<PortfolioHoldingResponse> responses = new ArrayList<>();
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal currentValue = BigDecimal.ZERO;

        for (AggregatedPosition position : positions.values()) {
            BigDecimal marketPrice = prices.get(position.coinId());
            boolean priceAvailable = marketPrice != null;
            BigDecimal invested = position.invested();
            BigDecimal value = priceAvailable
                    ? position.quantity().multiply(marketPrice)
                    : invested;

            invested = invested.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            value = value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            responses.add(new PortfolioHoldingResponse(
                    position.coinId(),
                    position.quantity(),
                    invested,
                    value,
                    value.subtract(invested),
                    priceAvailable));

            totalInvested = totalInvested.add(invested);
            currentValue = currentValue.add(value);
        }

        BigDecimal profitLoss = currentValue.subtract(totalInvested);
        BigDecimal percentage = totalInvested.signum() == 0
                ? BigDecimal.ZERO.setScale(PERCENT_SCALE, RoundingMode.HALF_UP)
                : profitLoss.multiply(BigDecimal.valueOf(100))
                        .divide(totalInvested, PERCENT_SCALE, RoundingMode.HALF_UP);

        return new PortfolioResponse(
                userId,
                totalInvested.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                currentValue.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                profitLoss.setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                percentage,
                List.copyOf(responses));
    }

    /**
     * Loads the latest price for every coin into a lookup map.
     *
     * @return coin symbol to market price
     */
    private Map<String, BigDecimal> latestPrices() {
        Map<String, BigDecimal> prices = new LinkedHashMap<>();
        for (CoinPrice price : coinPriceRepository.findAllByOrderByCoinIdAsc()) {
            prices.put(price.getCoinId(), price.getPrice());
        }
        return prices;
    }

    /**
     * Ensures the user exists before valuation.
     *
     * @param userId owner user id
     */
    private void requireUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id '" + userId + "'");
        }
    }

    /**
     * Mutable accumulator for combining multiple purchases of the same coin.
     *
     * @param coinId   coin symbol
     * @param quantity total quantity
     * @param invested total invested amount
     */
    private record AggregatedPosition(String coinId, BigDecimal quantity, BigDecimal invested) {

        /**
         * Creates the first position from a holding.
         *
         * @param holding persisted holding
         * @return aggregated position
         */
        static AggregatedPosition from(Holding holding) {
            return new AggregatedPosition(
                    holding.getCoinId(),
                    holding.getQuantity(),
                    holding.getQuantity().multiply(holding.getBuyPrice()));
        }

        /**
         * Combines two positions for the same coin.
         *
         * @param other position to add
         * @return combined position
         */
        AggregatedPosition combine(AggregatedPosition other) {
            return new AggregatedPosition(
                    coinId,
                    quantity.add(other.quantity),
                    invested.add(other.invested));
        }
    }
}
