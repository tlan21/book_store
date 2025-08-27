package com.library.management;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration test to verify the application context loads successfully
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@SpringBootTest
@ActiveProfiles("test")
class LibraryManagementApplicationTests {

    @Test
    void contextLoads() {
        // This test will pass if the application context loads successfully
        // It validates that all beans are properly configured and can be instantiated
    }
}