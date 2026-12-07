package com.example.cryptotracker.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.cryptotracker.model.User;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : User Management
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Spring Data MongoDB repository for the "users" collection. It provides the
 * standard MongoRepository CRUD operations and derived queries needed to find
 * a profile by email and to check email uniqueness efficiently.
 */
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Finds a user by email address.
     *
     * @param email normalized email address
     * @return the matching user, if one exists
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether an email address is already registered.
     *
     * @param email normalized email address
     * @return true when a matching user exists
     */
    boolean existsByEmail(String email);
}
