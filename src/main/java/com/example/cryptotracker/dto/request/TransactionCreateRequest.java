package com.example.cryptotracker.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Transaction History
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body for recording a buy or sell transaction. The type is limited
 * to BUY/SELL, quantities and prices must be positive, fees cannot be negative
 * and the execution time cannot be in the future.
 */
public record TransactionCreateRequest(

        @NotBlank(message = "Coin id is required")
        String coinId,

        @NotBlank(message = "Transaction type is required")
        @Pattern(regexp = "BUY|SELL", message = "Transaction type must be BUY or SELL")
        String type,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Quantity must be greater than zero")
        @Digits(integer = 18, fraction = 8, message = "Quantity supports up to 18 digits and 8 decimals")
        BigDecimal quantity,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
        @Digits(integer = 18, fraction = 8, message = "Price supports up to 18 digits and 8 decimals")
        BigDecimal price,

        @DecimalMin(value = "0.0", message = "Fee cannot be negative")
        @Digits(integer = 18, fraction = 8, message = "Fee supports up to 18 digits and 8 decimals")
        BigDecimal fee,

        @NotNull(message = "Transaction time is required")
        @PastOrPresent(message = "Transaction time cannot be in the future")
        LocalDateTime transactedAt,

        @Size(max = 250, message = "Notes must not exceed 250 characters")
        String notes) {
}
