package com.example.cryptotracker.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the duplicate-resource domain exception. They verify message
 * preservation, runtime type behavior and the absence of a cause so the global
 * handler can translate it into an HTTP 409 conflict.
 */
class DuplicateResourceExceptionTest {

    /**
     * Verifies that the supplied message is preserved.
     */
    @Test
    void preservesMessage() {
        DuplicateResourceException exception =
                new DuplicateResourceException("A user with email 'ravi@mail.com' already exists");

        assertThat(exception.getMessage())
                .isEqualTo("A user with email 'ravi@mail.com' already exists");
    }

    /**
     * Verifies that the exception is unchecked.
     */
    @Test
    void isRuntimeException() {
        DuplicateResourceException exception = new DuplicateResourceException("duplicate");

        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    /**
     * Verifies that the exception can be caught as a runtime exception.
     */
    @Test
    void canBeCaughtAsRuntimeException() {
        assertThatThrownBy(() -> {
            throw new DuplicateResourceException("duplicate");
        })
                .isInstanceOf(RuntimeException.class)
                .hasMessage("duplicate");
    }

    /**
     * Verifies that a null message is accepted without failing construction.
     */
    @Test
    void allowsNullMessage() {
        DuplicateResourceException exception = new DuplicateResourceException(null);

        assertThat(exception.getMessage()).isNull();
    }

    /**
     * Verifies that the exception does not manufacture a cause.
     */
    @Test
    void hasNoCause() {
        DuplicateResourceException exception = new DuplicateResourceException("duplicate");

        assertThat(exception.getCause()).isNull();
    }
}
