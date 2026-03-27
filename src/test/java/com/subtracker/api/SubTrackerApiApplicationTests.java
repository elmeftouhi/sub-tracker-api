package com.subtracker.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Basic application context test.
 * Verifies that the Spring Boot application can start.
 */
@SpringBootTest
@ActiveProfiles("test")
class SubTrackerApiApplicationTests {

    @Test
    void contextLoads() {
        // If this test passes, the Spring context loaded successfully
    }
}
