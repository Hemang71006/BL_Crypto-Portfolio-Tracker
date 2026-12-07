package com.example.cryptotracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.request.HoldingCreateRequest;
import com.example.cryptotracker.dto.request.HoldingUpdateRequest;
import com.example.cryptotracker.dto.response.HoldingResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.HoldingService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for holding creation and retrieval. They verify status codes,
 * JSON contracts, request validation and missing user/coin errors.
 */
@WebMvcTest(HoldingController.class)
class HoldingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private HoldingService holdingService;

    /**
     * Verifies successful holding creation.
     */
    @Test
    void createReturnsCreatedHolding() throws Exception {
        when(holdingService.create(eq("u1"), any(HoldingCreateRequest.class)))
                .thenReturn(response("h1", "u1", "BTC"));

        mockMvc.perform(post("/users/u1/holdings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request("BTC"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("h1"))
                .andExpect(jsonPath("$.coinId").value("BTC"))
                .andExpect(jsonPath("$.quantity").value(0.5));
    }

    /**
     * Verifies that zero quantity is rejected.
     */
    @Test
    void createRejectsZeroQuantity() throws Exception {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", BigDecimal.ZERO, new BigDecimal("45000"), LocalDate.of(2026, 2, 1));

        mockMvc.perform(post("/users/u1/holdings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.quantity").exists());

        verify(holdingService, never()).create(any(), any());
    }

    /**
     * Verifies that a future buy date is rejected.
     */
    @Test
    void createRejectsFutureBuyDate() throws Exception {
        HoldingCreateRequest request = new HoldingCreateRequest(
                "BTC", new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.now().plusDays(1));

        mockMvc.perform(post("/users/u1/holdings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.buyDate").exists());
    }

    /**
     * Verifies holding retrieval for a user.
     */
    @Test
    void getByUserIdReturnsHoldings() throws Exception {
        when(holdingService.getByUserId("u1"))
                .thenReturn(List.of(response("h1", "u1", "BTC")));

        mockMvc.perform(get("/users/u1/holdings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("h1"))
                .andExpect(jsonPath("$[0].coinId").value("BTC"));
    }

    /**
     * Verifies the 404 response for a missing user.
     */
    @Test
    void getByUserIdReturnsNotFoundForMissingUser() throws Exception {
        when(holdingService.getByUserId("missing"))
                .thenThrow(new ResourceNotFoundException("User not found with id 'missing'"));

        mockMvc.perform(get("/users/missing/holdings"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found with id 'missing'"));
    }

    /**
     * Verifies the 404 response for a missing coin.
     */
    @Test
    void createReturnsNotFoundForMissingCoin() throws Exception {
        when(holdingService.create(eq("u1"), any(HoldingCreateRequest.class)))
                .thenThrow(new ResourceNotFoundException("Coin not found with id 'DOGE'"));

        mockMvc.perform(post("/users/u1/holdings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request("DOGE"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Coin not found with id 'DOGE'"));
    }

    /**
     * Verifies successful update of a holding.
     */
    @Test
    void updateReturnsUpdatedHolding() throws Exception {
        when(holdingService.update(eq("u1"), eq("h1"), any(HoldingUpdateRequest.class)))
                .thenReturn(new HoldingResponse(
                        "h1", "u1", "ETH", new BigDecimal("2.5"), new BigDecimal("1800"),
                        LocalDate.of(2026, 4, 1)));

        mockMvc.perform(put("/users/u1/holdings/h1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinId").value("ETH"))
                .andExpect(jsonPath("$.quantity").value(2.5));
    }

    /**
     * Verifies that an invalid update body is rejected.
     */
    @Test
    void updateRejectsInvalidBody() throws Exception {
        HoldingUpdateRequest invalid = new HoldingUpdateRequest(
                "ETH", BigDecimal.ZERO, new BigDecimal("1800"), LocalDate.of(2026, 4, 1));

        mockMvc.perform(put("/users/u1/holdings/h1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.quantity").exists());

        verify(holdingService, never()).update(any(), any(), any());
    }

    /**
     * Verifies the 403 response for another user's holding.
     */
    @Test
    void updateReturnsForbiddenForForeignHolding() throws Exception {
        when(holdingService.update(eq("u1"), eq("h1"), any(HoldingUpdateRequest.class)))
                .thenThrow(new ForbiddenOperationException("Holding 'h1' does not belong to user 'u1'"));

        mockMvc.perform(put("/users/u1/holdings/h1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Holding 'h1' does not belong to user 'u1'"));
    }

    /**
     * Verifies that deletion returns 204.
     */
    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/users/u1/holdings/h1"))
                .andExpect(status().isNoContent());

        verify(holdingService).delete("u1", "h1");
    }

    /**
     * Verifies the 404 response for a missing holding.
     */
    @Test
    void deleteReturnsNotFoundForMissingHolding() throws Exception {
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Holding not found with id 'missing'"))
                .when(holdingService).delete("u1", "missing");

        mockMvc.perform(delete("/users/u1/holdings/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Holding not found with id 'missing'"));
    }

    /**
     * Builds a valid update request.
     *
     * @return update request
     */
    private HoldingUpdateRequest updateRequest() {
        return new HoldingUpdateRequest(
                "ETH", new BigDecimal("2.5"), new BigDecimal("1800"), LocalDate.of(2026, 4, 1));
    }

    /**
     * Builds a valid request.
     *
     * @param coinId coin id
     * @return holding request
     */
    private HoldingCreateRequest request(String coinId) {
        return new HoldingCreateRequest(
                coinId, new BigDecimal("0.5"), new BigDecimal("45000"), LocalDate.of(2026, 2, 1));
    }

    /**
     * Builds a holding response.
     *
     * @param id     holding id
     * @param userId user id
     * @param coinId coin id
     * @return response DTO
     */
    private HoldingResponse response(String id, String userId, String coinId) {
        return new HoldingResponse(
                id, userId, coinId, new BigDecimal("0.5"), new BigDecimal("45000"),
                LocalDate.of(2026, 2, 1));
    }
}
