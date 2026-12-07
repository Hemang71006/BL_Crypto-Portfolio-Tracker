package com.example.cryptotracker.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * MongoDB document that represents an application user in the "users"
 * collection. It stores the profile details, the BCrypt password hash and the
 * registration timestamp. The email field carries a unique index so duplicate
 * accounts cannot be created even under concurrent requests.
 */
@Document(collection = "users")
public class User {

    // MongoDB generates the document identifier when a new user is inserted.
    @Id
    private String id;

    @Field("name")
    private String name;

    // A unique index guarantees one account per email address at the database level.
    @Indexed(unique = true)
    @Field("email")
    private String email;

    // Only the BCrypt hash is stored; the raw password never reaches MongoDB.
    @Field("password")
    private String password;

    @Field("createdAt")
    private LocalDateTime createdAt;

    /**
     * Creates an empty user instance for Spring Data MongoDB materialization.
     */
    public User() {
        // Required by the persistence framework.
    }

    /**
     * Creates a user with the values required during registration.
     *
     * @param name      display name of the user
     * @param email     normalized email address
     * @param password  BCrypt password hash
     * @param createdAt registration timestamp
     */
    public User(String name, String email, String password, LocalDateTime createdAt) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
