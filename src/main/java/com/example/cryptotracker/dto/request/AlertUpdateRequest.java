package com.example.cryptotracker.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Price Alerts
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Request body for changing an alert threshold, condition or activation
 * state. The coin reference is immutable so history stays attributable.
 */
public record AlertUpdateRequest(

        @NotNull(message = "Target price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Target price must be greater than zero")
        @Digits(integer = 18, fraction = 8, message = "Target price supports up to 18 digits and 8 decimals")
        BigDecimal targetPrice,

        @NotBlank(message = "Condition is required")
        @Pattern(regexp = "ABOVE|BELOW", message = "Condition must be ABOVE or BELOW")
        String condition,

        @NotNull(message = "Active flag is required")
        Boolean active) {
}
