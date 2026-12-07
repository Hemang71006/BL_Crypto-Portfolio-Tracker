package com.example.cryptotracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.request.AlertCreateRequest;
import com.example.cryptotracker.dto.request.AlertUpdateRequest;
import com.example.cryptotracker.dto.response.AlertResponse;
import com.example.cryptotracker.exception.ForbiddenOperationException;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.AlertService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the alert endpoints. They verify creation, listing,
 * updates, deletion, evaluation and error handling.
 */
@WebMvcTest(AlertController.class)
class AlertControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AlertService alertService;

    /**
     * Verifies successful alert creation.
     */
    @Test
    void createReturnsCreatedAlert() throws Exception {
        when(alertService.create(eq("u1"), any(AlertCreateRequest.class)))
                .thenReturn(response(true, null));

        mockMvc.perform(post("/users/u1/alerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlertCreateRequest("BTC", new BigDecimal("70000"), "ABOVE"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.coinId").value("BTC"))
                .andExpect(jsonPath("$.condition").value("ABOVE"));
    }

    /**
     * Verifies that an invalid condition is rejected.
     */
    @Test
    void createRejectsInvalidCondition() throws Exception {
        mockMvc.perform(post("/users/u1/alerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlertCreateRequest("BTC", new BigDecimal("70000"), "CROSSES"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.condition").exists());

        verify(alertService, never()).create(any(), any());
    }

    /**
     * Verifies listing alerts for a user.
     */
    @Test
    void getByUserIdReturnsAlerts() throws Exception {
        when(alertService.getByUserId("u1")).thenReturn(List.of(response(true, null)));

        mockMvc.perform(get("/users/u1/alerts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("a1"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    /**
     * Verifies a successful update.
     */
    @Test
    void updateReturnsUpdatedAlert() throws Exception {
        when(alertService.update(eq("u1"), eq("a1"), any(AlertUpdateRequest.class)))
                .thenReturn(response(false, LocalDateTime.of(2026, 4, 1, 9, 30)));

        mockMvc.perform(put("/users/u1/alerts/a1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlertUpdateRequest(new BigDecimal("65000"), "BELOW", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.triggeredAt").exists());
    }

    /**
     * Verifies the 403 response for another user's alert.
     */
    @Test
    void updateReturnsForbiddenForForeignAlert() throws Exception {
        when(alertService.update(eq("u1"), eq("a1"), any(AlertUpdateRequest.class)))
                .thenThrow(new ForbiddenOperationException("Alert does not belong to user 'u1'"));

        mockMvc.perform(put("/users/u1/alerts/a1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AlertUpdateRequest(new BigDecimal("65000"), "BELOW", true))))
                .andExpect(status().isForbidden());
    }

    /**
     * Verifies that deletion returns 204.
     */
    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/users/u1/alerts/a1"))
                .andExpect(status().isNoContent());

        verify(alertService).delete("u1", "a1");
    }

    /**
     * Verifies the 404 response for a missing alert.
     */
    @Test
    void deleteReturnsNotFoundForMissingAlert() throws Exception {
        doThrow(new ResourceNotFoundException("Alert not found with id 'missing'"))
                .when(alertService).delete("u1", "missing");

        mockMvc.perform(delete("/users/u1/alerts/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Alert not found with id 'missing'"));
    }

    /**
     * Verifies the evaluation endpoint.
     */
    @Test
    void evaluateReturnsTriggeredAlerts() throws Exception {
        when(alertService.evaluate("u1"))
                .thenReturn(List.of(response(false, LocalDateTime.of(2026, 4, 1, 9, 30))));

        mockMvc.perform(post("/users/u1/alerts/evaluate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].active").value(false));
    }

    /**
     * Builds an alert response.
     *
     * @param active      activation state
     * @param triggeredAt trigger timestamp
     * @return response DTO
     */
    private AlertResponse response(boolean active, LocalDateTime triggeredAt) {
        return new AlertResponse(
                "a1",
                "u1",
                "BTC",
                new BigDecimal("70000"),
                "ABOVE",
                active,
                LocalDateTime.of(2026, 3, 1, 8, 0),
                triggeredAt);
    }
}
