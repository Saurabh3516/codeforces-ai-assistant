package com.saurabh.codeforces.assistant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests to verify Codeforces API SDK is properly integrated
 */
public class CodeforcesApiIntegrationTest {

    @Test
    @DisplayName("Should be able to import Codeforces API classes")
    public void testCodeforcesApiImport() {
        // This test verifies that we can import and use Codeforces API classes
        try {
            Class<?> apiClass = Class.forName("ru.covariance.codeforcesapi.CodeforcesApi");
            assertThat(apiClass).isNotNull();
            
            Class<?> userClass = Class.forName("ru.covariance.codeforcesapi.entities.User");
            assertThat(userClass).isNotNull();
            
            Class<?> contestClass = Class.forName("ru.covariance.codeforcesapi.entities.Contest");
            assertThat(contestClass).isNotNull();
            
            System.out.println("✅ Codeforces API integration successful!");
            
        } catch (ClassNotFoundException e) {
            fail("Could not find Codeforces API classes: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Should be able to create CodeforcesApi instance")
    public void testCodeforcesApiInstantiation() {
        try {
            // Try to create an instance of CodeforcesApi
            Class<?> apiClass = Class.forName("ru.covariance.codeforcesapi.CodeforcesApi");
            Object apiInstance = apiClass.getDeclaredConstructor().newInstance();
            assertThat(apiInstance).isNotNull();
            
            System.out.println("✅ CodeforcesApi instance created successfully!");
            
        } catch (Exception e) {
            fail("Could not create CodeforcesApi instance: " + e.getMessage());
        }
    }
}
