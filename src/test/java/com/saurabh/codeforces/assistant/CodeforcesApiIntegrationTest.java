package com.saurabh.codeforces.assistant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.User;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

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

    @Test
    @DisplayName("Should be able to fetch user details for a valid user")
    @Timeout(value = 30, unit = TimeUnit.SECONDS) // 30 second timeout for API call
    public void testFetchUserDetails() {
        try {
            // Create CodeforcesApi instance
            CodeforcesApi api = new CodeforcesApi();
            
            // Fetch user details for a known active user (tourist is always a good test case)
            String targetHandle = "tourist";
            List<User> users = api.userInfo(Arrays.asList(targetHandle));
            
            // Verify we got a result
            assertThat(users).isNotNull();
            assertThat(users).hasSize(1);
            
            User user = users.get(0);
            assertThat(user).isNotNull();
            assertThat(user.getHandle()).isEqualTo(targetHandle);
            
            // Print user details
            System.out.println("✅ Successfully fetched user details:");
            System.out.println("   Handle: " + user.getHandle());
            System.out.println("   Rating: " + user.getRating());
            System.out.println("   Max Rating: " + user.getMaxRating());
            System.out.println("   Rank: " + user.getRank());
            System.out.println("   Max Rank: " + user.getMaxRank());
            System.out.println("   Contribution: " + user.getContribution());
            
            if (user.getCountry() != null) {
                System.out.println("   Country: " + user.getCountry());
            }
            if (user.getCity() != null) {
                System.out.println("   City: " + user.getCity());
            }
            if (user.getOrganization() != null) {
                System.out.println("   Organization: " + user.getOrganization());
            }
            
            // Verify that rating is reasonable (should be positive for an active user)
            assertThat(user.getRating()).isGreaterThan(0);
            assertThat(user.getMaxRating()).isGreaterThanOrEqualTo(user.getRating());
            
        } catch (CodeforcesApiException e) {
            fail("Codeforces API call failed: " + e.getMessage());
        } catch (Exception e) {
            fail("Unexpected error while fetching user details: " + e.getMessage());
        }
    }
}
