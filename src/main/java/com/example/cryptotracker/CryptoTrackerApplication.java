package com.example.cryptotracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Application Bootstrap
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Entry point of the Crypto Portfolio Tracker Spring Boot application.
 * It starts the embedded web server and triggers auto-configuration for the
 * REST layer, MongoDB persistence layer and validation support.
 */
@SpringBootApplication
public class CryptoTrackerApplication {

    /**
     * Starts the Spring Boot application.
     *
     * @param args command-line arguments supplied at startup
     */
    public static void main(String[] args) {
        // Delegate application startup and bean wiring to Spring Boot.
        SpringApplication.run(CryptoTrackerApplication.class, args);
    }
}
