package com.example.cryptotracker.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body used to record or refresh the latest market price of a coin.
 * The price must be positive and the currency must be a short ISO-style code.
 */
public record PriceUpsertRequest(

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than zero")
        @Digits(integer = 18, fraction = 8, message = "Price supports up to 18 digits and 8 decimals")
        BigDecimal price,

        @NotBlank(message = "Currency is required")
        @Pattern(regexp = "[A-Za-z]{3}", message = "Currency must be a 3-letter code")
        String currency,

        @Size(max = 50, message = "Source must not exceed 50 characters")
        String source) {
}
