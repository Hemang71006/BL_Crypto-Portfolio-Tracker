package com.example.cryptotracker.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Holdings Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the ownership-violation exception. They verify the message
 * contract and that the exception is an unchecked runtime error.
 */
class ForbiddenOperationExceptionTest {

    /**
     * Verifies the message is preserved.
     */
    @Test
    void storesMessage() {
        ForbiddenOperationException exception = new ForbiddenOperationException("not allowed");

        assertThat(exception.getMessage()).isEqualTo("not allowed");
    }

    /**
     * Verifies that the exception is unchecked.
     */
    @Test
    void isRuntimeException() {
        assertThat(new ForbiddenOperationException("x")).isInstanceOf(RuntimeException.class);
    }

    /**
     * Verifies that the exception can be thrown and caught.
     */
    @Test
    void canBeThrownAndCaught() {
        assertThatThrownBy(() -> {
            throw new ForbiddenOperationException("denied");
        })
                .isInstanceOf(ForbiddenOperationException.class)
                .hasMessage("denied");
    }

    /**
     * Verifies that null messages are accepted.
     */
    @Test
    void acceptsNullMessage() {
        assertThat(new ForbiddenOperationException(null).getMessage()).isNull();
    }

    /**
     * Verifies that the message appears in the formatted stack trace.
     */
    @Test
    void toStringContainsMessage() {
        assertThat(new ForbiddenOperationException("owner mismatch").toString())
                .contains("ForbiddenOperationException")
                .contains("owner mismatch");
    }
}
