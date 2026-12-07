package com.example.cryptotracker;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Project Name : Crypto Portfolio Tracker
 * Module       : Application Bootstrap
 * Author       : Hemang
 * Date         : 07-12-2026
 *
 * Description:
 * Verifies that the Spring application context starts successfully with the
 * configured web, MongoDB and validation auto-configuration. This bootstrap
 * class has no independent business behavior, so a context-load test is the
 * appropriate coverage at this stage.
 */
@SpringBootTest
class CryptoTrackerApplicationTests {

    /**
     * Ensures the application context can be created without configuration errors.
     */
    @Test
    void contextLoads() {
        // A successful context load indicates that the base wiring is valid.
    }
}
