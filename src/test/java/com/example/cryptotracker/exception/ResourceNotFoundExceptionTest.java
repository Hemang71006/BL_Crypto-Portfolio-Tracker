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
 * Unit tests for the not-found domain exception. They verify message
 * preservation, runtime type behavior and the absence of an unnecessary cause
 * so the global handler can map it to HTTP 404.
 */
class ResourceNotFoundExceptionTest {

    /**
     * Verifies that the supplied message is preserved.
     */
    @Test
    void preservesMessage() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("User not found with id 'missing'");

        assertThat(exception.getMessage()).isEqualTo("User not found with id 'missing'");
    }

    /**
     * Verifies that the exception is unchecked.
     */
    @Test
    void isRuntimeException() {
        ResourceNotFoundException exception = new ResourceNotFoundException("missing");

        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    /**
     * Verifies that the exception can be caught as a runtime exception.
     */
    @Test
    void canBeCaughtAsRuntimeException() {
        assertThatThrownBy(() -> {
            throw new ResourceNotFoundException("missing");
        })
                .isInstanceOf(RuntimeException.class)
                .hasMessage("missing");
    }

    /**
     * Verifies that a null message is accepted without failing construction.
     */
    @Test
    void allowsNullMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException(null);

        assertThat(exception.getMessage()).isNull();
    }

    /**
     * Verifies that the exception does not manufacture a cause.
     */
    @Test
    void hasNoCause() {
        ResourceNotFoundException exception = new ResourceNotFoundException("missing");

        assertThat(exception.getCause()).isNull();
    }
}
