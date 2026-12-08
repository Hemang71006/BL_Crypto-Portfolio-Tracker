package com.example.cryptotracker.validation;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Bean Validation constraint that limits a character sequence by its encoded
 * UTF-8 byte length rather than by its Java character count. BCrypt only reads
 * the first 72 bytes of a password, so multibyte Unicode passwords must be
 * measured in bytes to prevent silent truncation.
 */
@Documented
@Constraint(validatedBy = MaxUtf8BytesValidator.class)
@Target({FIELD, METHOD, PARAMETER, ANNOTATION_TYPE, RECORD_COMPONENT})
@Retention(RUNTIME)
public @interface MaxUtf8Bytes {

    /**
     * Default validation message. The {@code value} placeholder is replaced
     * with the configured byte limit.
     *
     * @return the violation message template
     */
    String message() default "must not exceed {value} UTF-8 bytes";

    /**
     * Validation groups supported by this constraint.
     *
     * @return the validation groups
     */
    Class<?>[] groups() default {};

    /**
     * Constraint payload used by Bean Validation clients.
     *
     * @return the payload types
     */
    Class<? extends Payload>[] payload() default {};

    /**
     * Maximum number of UTF-8 bytes allowed.
     *
     * @return the inclusive byte limit
     */
    int value() default 72;
}
