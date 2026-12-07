package com.example.cryptotracker.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body for adding a holding. Quantity and buy price must be positive
 * decimal values, the purchase date cannot be in the future, and the coin must
 * already exist in the coin master.
 */
public record HoldingCreateRequest(

        @NotBlank(message = "Coin id is required")
        String coinId,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Quantity must be greater than zero")
        @Digits(integer = 18, fraction = 8, message = "Quantity supports up to 18 digits and 8 decimals")
        BigDecimal quantity,

        @NotNull(message = "Buy price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Buy price must be greater than zero")
        @Digits(integer = 18, fraction = 8, message = "Buy price supports up to 18 digits and 8 decimals")
        BigDecimal buyPrice,

        @NotNull(message = "Buy date is required")
        @PastOrPresent(message = "Buy date cannot be in the future")
        LocalDate buyDate) {
}
