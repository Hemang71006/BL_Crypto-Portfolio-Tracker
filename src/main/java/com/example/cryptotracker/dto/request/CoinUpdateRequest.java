package com.example.cryptotracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Coin Master Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body for updating a coin's display information. The symbol is
 * immutable because it is the document identifier and is referenced by
 * holdings, prices and alerts.
 */
public record CoinUpdateRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Size(max = 50, message = "Category must not exceed 50 characters")
        String category) {
}
