package com.example.cryptotracker.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Unit tests for the User MongoDB document. They verify the collection
 * mapping, identifier mapping, unique email index and the constructor and
 * mutator behavior used by the service and repository layers.
 */
class UserTest {

    /**
     * Verifies that users are stored in the expected collection.
     */
    @Test
    void documentMapsToUsersCollection() {
        Document document = User.class.getAnnotation(Document.class);

        assertThat(document).isNotNull();
        assertThat(document.collection()).isEqualTo("users");
    }

    /**
     * Verifies that the id field is the MongoDB document identifier.
     */
    @Test
    void idFieldIsMappedAsDocumentIdentifier() throws Exception {
        Field idField = User.class.getDeclaredField("id");

        assertThat(idField.isAnnotationPresent(Id.class)).isTrue();
    }

    /**
     * Verifies that email has a unique index and the expected field name.
     */
    @Test
    void emailFieldHasUniqueIndexAndMappedName() throws Exception {
        var emailField = User.class.getDeclaredField("email");
        Indexed indexed = emailField.getAnnotation(Indexed.class);
        org.springframework.data.mongodb.core.mapping.Field mapped =
                emailField.getAnnotation(org.springframework.data.mongodb.core.mapping.Field.class);

        assertThat(indexed).isNotNull();
        assertThat(indexed.unique()).isTrue();
        assertThat(mapped).isNotNull();
        assertThat(mapped.value()).isEqualTo("email");
    }

    /**
     * Verifies that the registration constructor populates every field.
     */
    @Test
    void constructorPopulatesAllFields() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 7, 10, 0);

        User user = new User("Ravi", "ravi@mail.com", "bcrypt-hash", createdAt);

        assertThat(user.getName()).isEqualTo("Ravi");
        assertThat(user.getEmail()).isEqualTo("ravi@mail.com");
        assertThat(user.getPassword()).isEqualTo("bcrypt-hash");
        assertThat(user.getCreatedAt()).isEqualTo(createdAt);
    }

    /**
     * Verifies that the setters update all mutable profile fields.
     */
    @Test
    void settersUpdateMutableFields() {
        User user = new User();
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 7, 11, 0);

        user.setId("u1");
        user.setName("Ravi Kumar");
        user.setEmail("new@mail.com");
        user.setPassword("new-hash");
        user.setCreatedAt(createdAt);

        assertThat(user.getId()).isEqualTo("u1");
        assertThat(user.getName()).isEqualTo("Ravi Kumar");
        assertThat(user.getEmail()).isEqualTo("new@mail.com");
        assertThat(user.getPassword()).isEqualTo("new-hash");
        assertThat(user.getCreatedAt()).isEqualTo(createdAt);
    }
}
