package com.example.cryptotracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body for adding a cryptocurrency to the master list. The symbol is
 * restricted to a short alphanumeric code and becomes the MongoDB document id.
 */
public record CoinCreateRequest(

        @NotBlank(message = "Symbol is required")
        @Pattern(regexp = "[A-Za-z0-9]{2,10}",
                message = "Symbol must contain 2 to 10 letters or digits")
        String symbol,

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Size(max = 50, message = "Category must not exceed 50 characters")
        String category) {
}
