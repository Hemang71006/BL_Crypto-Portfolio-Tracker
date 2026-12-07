package com.example.cryptotracker.service.impl;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.example.cryptotracker.dto.request.HoldingCreateRequest;
import com.example.cryptotracker.dto.request.HoldingUpdateRequest;
import com.example.cryptotracker.dto.response.HoldingResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.model.Holding;
import com.example.cryptotracker.repository.CoinRepository;
import com.example.cryptotracker.repository.HoldingRepository;
import com.example.cryptotracker.repository.UserRepository;
import com.example.cryptotracker.service.HoldingService;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Implementation of the holdings service. It verifies that the referenced user
 * and coin exist, normalizes the coin symbol and persists one document per
 * purchase so multiple buys of the same coin remain independently traceable.
 */
@Service
public class HoldingServiceImpl implements HoldingService {

    private final HoldingRepository holdingRepository;
    private final UserRepository userRepository;
    private final CoinRepository coinRepository;

    /**
     * Creates the service with its repository dependencies.
     *
     * @param holdingRepository MongoDB holding repository
     * @param userRepository    MongoDB user repository
     * @param coinRepository    MongoDB coin repository
     */
    public HoldingServiceImpl(
            HoldingRepository holdingRepository,
            UserRepository userRepository,
            CoinRepository coinRepository) {
        this.holdingRepository = holdingRepository;
        this.userRepository = userRepository;
        this.coinRepository = coinRepository;
    }

    /**
     * Validates references and creates a new holding.
     *
     * @param userId  owner user id
     * @param request validated holding request
     * @return the created holding
     */
    @Override
    public HoldingResponse create(String userId, HoldingCreateRequest request) {
        requireUser(userId);
        String coinId = normalizeCoinId(request.coinId());
        requireCoin(coinId);

        Holding holding = new Holding(
                userId,
                coinId,
                request.quantity(),
                request.buyPrice(),
                request.buyDate());

        return mapToResponse(holdingRepository.save(holding));
    }

    /**
     * Returns a user's holdings ordered by newest purchase first.
     *
     * @param userId owner user id
     * @return sorted holdings
     */
    @Override
    public List<HoldingResponse> getByUserId(String userId) {
        requireUser(userId);

        return holdingRepository.findByUserIdOrderByBuyDateDesc(userId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Updates a holding after verifying ownership and the referenced coin.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     * @param request   validated update request
     * @return the updated holding
     */
    @Override
    public HoldingResponse update(String userId, String holdingId, HoldingUpdateRequest request) {
        requireUser(userId);
        Holding holding = findOwnedHolding(userId, holdingId);

        String coinId = normalizeCoinId(request.coinId());
        requireCoin(coinId);

        holding.setCoinId(coinId);
        holding.setQuantity(request.quantity());
        holding.setBuyPrice(request.buyPrice());
        holding.setBuyDate(request.buyDate());

        return mapToResponse(holdingRepository.save(holding));
    }

    /**
     * Deletes a holding after verifying that the user owns it.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     */
    @Override
    public void delete(String userId, String holdingId) {
        requireUser(userId);
        holdingRepository.delete(findOwnedHolding(userId, holdingId));
    }

    /**
     * Loads a holding and confirms it belongs to the requesting user.
     *
     * @param userId    owner user id
     * @param holdingId holding document id
     * @return the owned holding
     */
    private Holding findOwnedHolding(String userId, String holdingId) {
        Holding holding = holdingRepository.findById(holdingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Holding not found with id '" + holdingId + "'"));

        if (!userId.equals(holding.getUserId())) {
            throw new ForbiddenOperationException(
                    "Holding '" + holdingId + "' does not belong to user '" + userId + "'");
        }

        return holding;
    }

    /**
     * Ensures the owning user exists.
     *
     * @param userId owner user id
     */
    private void requireUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id '" + userId + "'");
        }
    }

    /**
     * Ensures the referenced coin exists.
     *
     * @param coinId coin symbol
     */
    private void requireCoin(String coinId) {
        if (!coinRepository.existsById(coinId)) {
            throw new ResourceNotFoundException("Coin not found with id '" + coinId + "'");
        }
    }

    /**
     * Normalizes coin symbols stored on holdings.
     *
     * @param coinId raw coin symbol
     * @return upper-case symbol
     */
    private String normalizeCoinId(String coinId) {
        return coinId.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Converts a holding document into its API representation.
     *
     * @param holding persisted holding
     * @return response DTO
     */
    private HoldingResponse mapToResponse(Holding holding) {
        return new HoldingResponse(
                holding.getId(),
                holding.getUserId(),
                holding.getCoinId(),
                holding.getQuantity(),
                holding.getBuyPrice(),
                holding.getBuyDate());
    }
}
