package com.example.cryptotracker.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.RecordComponent;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the public user response DTO. They verify value access,
 * record equality semantics and, most importantly, that no password component
 * exists in the API response contract.
 */
class UserResponseTest {

    /**
     * Verifies that every public profile field is exposed.
     */
    @Test
    void exposesProfileFields() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 7, 10, 0);

        UserResponse response = new UserResponse("u1", "Ravi", "ravi@mail.com", createdAt);

        assertThat(response.id()).isEqualTo("u1");
        assertThat(response.name()).isEqualTo("Ravi");
        assertThat(response.email()).isEqualTo("ravi@mail.com");
        assertThat(response.createdAt()).isEqualTo(createdAt);
    }

    /**
     * Verifies that records with identical values are equal.
     */
    @Test
    void recordsWithSameValuesAreEqual() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 7, 10, 0);
        UserResponse first = new UserResponse("u1", "Ravi", "ravi@mail.com", createdAt);
        UserResponse second = new UserResponse("u1", "Ravi", "ravi@mail.com", createdAt);

        assertThat(first).isEqualTo(second);
    }

    /**
     * Verifies that a changed field makes records unequal.
     */
    @Test
    void recordsWithDifferentValuesAreNotEqual() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 7, 10, 0);
        UserResponse first = new UserResponse("u1", "Ravi", "ravi@mail.com", createdAt);
        UserResponse second = new UserResponse("u1", "Ravi Kumar", "ravi@mail.com", createdAt);

        assertThat(first).isNotEqualTo(second);
    }

    /**
     * Verifies the hashCode contract for equal records.
     */
    @Test
    void equalRecordsShareHashCode() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 7, 10, 0);
        UserResponse first = new UserResponse("u1", "Ravi", "ravi@mail.com", createdAt);
        UserResponse second = new UserResponse("u1", "Ravi", "ravi@mail.com", createdAt);

        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    /**
     * Verifies that the response contract contains no password field.
     */
    @Test
    void responseDoesNotDeclarePasswordComponent() {
        List<String> components = Arrays.stream(UserResponse.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components)
                .containsExactlyInAnyOrder("id", "name", "email", "createdAt")
                .doesNotContain("password");
    }
}
