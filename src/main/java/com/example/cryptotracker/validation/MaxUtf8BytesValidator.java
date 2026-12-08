package com.example.cryptotracker.validation;

import java.nio.charset.StandardCharsets;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Validator behind the {@link MaxUtf8Bytes} constraint. It encodes the value
 * with UTF-8 and compares the resulting byte length against the configured
 * limit. Null values are considered valid so that {@code @NotBlank} remains the
 * single source of the required-field message.
 */
public class MaxUtf8BytesValidator implements ConstraintValidator<MaxUtf8Bytes, CharSequence> {

    private int maxBytes;

    /**
     * Captures the byte limit declared on the annotation.
     *
     * @param constraintAnnotation the active constraint declaration
     */
    @Override
    public void initialize(MaxUtf8Bytes constraintAnnotation) {
        this.maxBytes = constraintAnnotation.value();
    }

    /**
     * Checks whether the supplied value fits within the UTF-8 byte limit.
     *
     * @param value   value to validate, may be {@code null}
     * @param context validation context supplied by the framework
     * @return {@code true} when the value is null or within the byte limit
     */
    @Override
    public boolean isValid(CharSequence value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        // Measuring the encoded bytes is what actually matters for BCrypt.
        int byteLength = value.toString().getBytes(StandardCharsets.UTF_8).length;
        return byteLength <= maxBytes;
    }
}
