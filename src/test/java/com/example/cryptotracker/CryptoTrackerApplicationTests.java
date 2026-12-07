package com.example.cryptotracker;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.cryptotracker.repository.UserRepository;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Application Bootstrap
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Verifies that the Spring application context starts successfully and that
 * the core configuration is present: the bootstrap annotation, application
 * name, BCrypt encoder bean and MongoDB repository bean.
 */
@SpringBootTest(properties = "spring.data.mongodb.database=crypto_portfolio_tracker_test")
class CryptoTrackerApplicationTests {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * Ensures the application context can be created without configuration errors.
     */
    @Test
    void contextLoads() {
        // A successful context load indicates that the base wiring is valid.
    }

    /**
     * Verifies that the entry point carries the Spring Boot annotation.
     */
    @Test
    void applicationClassIsAnnotatedAsSpringBootApplication() {
        assertThat(CryptoTrackerApplication.class.isAnnotationPresent(SpringBootApplication.class))
                .isTrue();
    }

    /**
     * Verifies that the configured password encoder uses BCrypt.
     */
    @Test
    void passwordEncoderBeanUsesBcrypt() {
        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
    }

    /**
     * Verifies that the MongoDB user repository is available to the context.
     */
    @Test
    void userRepositoryBeanIsAvailable() {
        assertThat(userRepository).isNotNull();
    }

    /**
     * Verifies that the application name is configured.
     */
    @Test
    void applicationNameIsConfigured() {
        assertThat(applicationName).isEqualTo("crypto-portfolio-tracker");
    }
}
