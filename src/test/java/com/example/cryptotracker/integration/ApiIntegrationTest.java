package com.example.cryptotracker.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.cryptotracker.model.Alert;
import com.example.cryptotracker.model.Coin;
import com.example.cryptotracker.model.CoinPrice;
import com.example.cryptotracker.model.Holding;
import com.example.cryptotracker.model.PriceHistory;
import com.example.cryptotracker.model.Transaction;
import com.example.cryptotracker.model.User;
import com.example.cryptotracker.model.Watchlist;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Final Integration
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Full-stack integration tests for UC11. They boot the complete Spring
 * application against an isolated MongoDB database, exercise the major APIs
 * end to end, verify the referential-integrity conflict for coin deletion and
 * assert that the optimization indexes declared on the documents exist.
 */
@SpringBootTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * Removes documents before each test while preserving the generated
     * indexes so index assertions remain valid.
     */
    @BeforeEach
    void cleanCollections() {
        mongoTemplate.remove(new Query(), User.class);
        mongoTemplate.remove(new Query(), Coin.class);
        mongoTemplate.remove(new Query(), CoinPrice.class);
        mongoTemplate.remove(new Query(), PriceHistory.class);
        mongoTemplate.remove(new Query(), Holding.class);
        mongoTemplate.remove(new Query(), Alert.class);
        mongoTemplate.remove(new Query(), Transaction.class);
        mongoTemplate.remove(new Query(), Watchlist.class);
    }

    /**
     * Verifies the complete user, coin, price, holding, portfolio and
     * referential-integrity flow through the real HTTP layer.
     */
    @Test
    void endToEndPortfolioFlow() throws Exception {
        String userId = registerUser();
        createCoin("BTC");

        mockMvc.perform(put("/coins/BTC/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"price":65000,"currency":"USD","source":"manual"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coinId").value("BTC"))
                .andExpect(jsonPath("$.currency").value("USD"));

        mockMvc.perform(post("/users/" + userId + "/holdings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"coinId":"btc","quantity":0.5,"buyPrice":45000,"buyDate":"2026-01-01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.coinId").value("BTC"));

        mockMvc.perform(get("/users/" + userId + "/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.holdings[0].coinId").value("BTC"));

        MvcResult portfolioResult = mockMvc.perform(get("/users/" + userId + "/portfolio"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode portfolio = objectMapper.readTree(
                portfolioResult.getResponse().getContentAsString());
        assertThat(portfolio.get("totalInvested").decimalValue()).isEqualByComparingTo("22500");
        assertThat(portfolio.get("currentValue").decimalValue()).isEqualByComparingTo("32500");
        assertThat(portfolio.get("profitLoss").decimalValue()).isEqualByComparingTo("10000");

        mockMvc.perform(get("/users/" + userId + "/analytics/profit-loss"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bestPerformer.coinId").value("BTC"))
                .andExpect(jsonPath("$.worstPerformer.coinId").value("BTC"));

        mockMvc.perform(get("/users/" + userId + "/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.positionCount").value(1))
                .andExpect(jsonPath("$.transactionCount").value(0))
                .andExpect(jsonPath("$.activeAlertCount").value(0))
                .andExpect(jsonPath("$.watchlistCount").value(0))
                .andExpect(jsonPath("$.topPerformer").value("BTC"));

        mockMvc.perform(get("/coins/BTC/price/history"))
                .andExpect(status().isOk());

        // The coin is still referenced by the holding, so deletion is blocked.
        mockMvc.perform(delete("/coins/BTC"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        org.hamcrest.Matchers.containsString("holdings")));
    }

    /**
     * Verifies that validation is applied consistently at the API boundary.
     */
    @Test
    void invalidRequestsAreRejectedBeforeServiceExecution() throws Exception {
        mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ravi","email":"ravi@mail.com","password":"short"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        createCoin("BTC");

        mockMvc.perform(post("/users/unknown/holdings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"coinId":"BTC","quantity":-1,"buyPrice":45000,"buyDate":"2026-01-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.quantity").exists());
    }

    /**
     * Verifies that the optimization indexes declared for UC11 are created.
     */
    @Test
    void requiredIndexesAreCreated() {
        assertThat(indexNames(Holding.class))
                .contains("user_coin_idx", "user_buy_date_idx");
        assertThat(indexNames(Transaction.class))
                .contains("user_time_idx", "user_coin_time_idx");
        assertThat(indexNames(Alert.class)).contains("user_active_idx");
        assertThat(indexNames(PriceHistory.class)).contains("coin_recorded_idx");
    }

    /**
     * Registers a user and returns its generated id.
     *
     * @return generated user id
     * @throws Exception when the request cannot be executed
     */
    private String registerUser() throws Exception {
        MvcResult result = mockMvc.perform(post("/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ravi","email":"ravi@mail.com","password":"password123"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("id").asText();
    }

    /**
     * Creates a coin through the API.
     *
     * @param symbol coin symbol
     * @throws Exception when the request cannot be executed
     */
    private void createCoin(String symbol) throws Exception {
        mockMvc.perform(post("/coins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"symbol":"%s","name":"Bitcoin","category":"Store of Value"}
                                """.formatted(symbol)))
                .andExpect(status().isCreated());
    }

    /**
     * Returns the index names created for a document type.
     *
     * @param type document class
     * @return set of index names
     */
    private Set<String> indexNames(Class<?> type) {
        return mongoTemplate.indexOps(type).getIndexInfo().stream()
                .map(IndexInfo::getName)
                .collect(Collectors.toSet());
    }
}
