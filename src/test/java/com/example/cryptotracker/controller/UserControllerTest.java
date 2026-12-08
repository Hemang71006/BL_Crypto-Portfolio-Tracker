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

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cryptotracker.dto.request.UserRegisterRequest;
import com.example.cryptotracker.dto.request.UserUpdateRequest;
import com.example.cryptotracker.dto.response.UserResponse;
import com.example.cryptotracker.exception.ResourceNotFoundException;
import com.example.cryptotracker.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MockMvc tests for the user REST endpoints. They verify HTTP status codes,
 * JSON response contracts, validation failures and centralized error handling
 * while mocking the service layer.
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    /**
     * Verifies successful registration returns 201 and never exposes a password.
     */
    @Test
    void registerReturnsCreatedProfileWithoutPassword() throws Exception {
        UserResponse response = response("u1", "Ravi", "ravi@mail.com");
        when(userService.register(any(UserRegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Ravi", "ravi@mail.com", "password123"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("u1"))
                .andExpect(jsonPath("$.name").value("Ravi"))
                .andExpect(jsonPath("$.email").value("ravi@mail.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    /**
     * Verifies an invalid email is rejected with a field-level error.
     */
    @Test
    void registerRejectsInvalidEmail() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Ravi", "not-an-email", "password123"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        verify(userService, never()).register(any(UserRegisterRequest.class));
    }

    /**
     * Verifies a short password is rejected by validation.
     */
    @Test
    void registerRejectsShortPassword() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Ravi", "ravi@mail.com", "short"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    /**
     * Verifies a multibyte password of exactly 72 UTF-8 bytes is accepted.
     */
    @Test
    void registerAcceptsMultibytePasswordAtExactByteLimit() throws Exception {
        when(userService.register(any(UserRegisterRequest.class)))
                .thenReturn(response("u1", "Ravi", "ravi@mail.com"));

        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Ravi", "ravi@mail.com", "é".repeat(36)))))
                .andExpect(status().isCreated());
    }

    /**
     * Verifies a multibyte password above 72 UTF-8 bytes is rejected with a
     * field-level error before the service is called.
     */
    @Test
    void registerRejectsMultibytePasswordOverByteLimit() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserRegisterRequest("Ravi", "ravi@mail.com", "é".repeat(37)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        verify(userService, never()).register(any(UserRegisterRequest.class));
    }

    /**
     * Verifies a profile can be fetched by id.
     */
    @Test
    void getByIdReturnsProfile() throws Exception {
        when(userService.getById("u1")).thenReturn(response("u1", "Ravi", "ravi@mail.com"));

        mockMvc.perform(get("/users/u1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("u1"))
                .andExpect(jsonPath("$.email").value("ravi@mail.com"));
    }

    /**
     * Verifies a missing profile produces the standardized 404 payload.
     */
    @Test
    void getByIdReturnsNotFoundForMissingUser() throws Exception {
        when(userService.getById("missing"))
                .thenThrow(new ResourceNotFoundException("User not found with id 'missing'"));

        mockMvc.perform(get("/users/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User not found with id 'missing'"))
                .andExpect(jsonPath("$.path").value("/users/missing"));
    }

    /**
     * Verifies an update returns the changed profile.
     */
    @Test
    void updateReturnsUpdatedProfile() throws Exception {
        when(userService.update(eq("u1"), any(UserUpdateRequest.class)))
                .thenReturn(response("u1", "Ravi Kumar", "new@mail.com"));

        mockMvc.perform(put("/users/u1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserUpdateRequest("Ravi Kumar", "new@mail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ravi Kumar"))
                .andExpect(jsonPath("$.email").value("new@mail.com"));
    }

    /**
     * Verifies a blank name on update is rejected.
     */
    @Test
    void updateRejectsBlankName() throws Exception {
        mockMvc.perform(put("/users/u1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UserUpdateRequest("", "ravi@mail.com"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    /**
     * Verifies deletion returns 204 and delegates to the service.
     */
    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/users/u1"))
                .andExpect(status().isNoContent());

        verify(userService).delete("u1");
    }

    /**
     * Builds a standard user response for controller tests.
     *
     * @param id    document id
     * @param name  display name
     * @param email email address
     * @return a response DTO
     */
    private UserResponse response(String id, String name, String email) {
        return new UserResponse(id, name, email, LocalDateTime.of(2026, 12, 7, 10, 0));
    }
}
