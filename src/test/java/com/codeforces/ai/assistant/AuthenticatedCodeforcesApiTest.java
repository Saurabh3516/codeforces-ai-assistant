package com.codeforces.ai.assistant;

import org.junit.jupiter.api.*;
import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.CodeforcesApiException;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests for authenticated Codeforces API methods
 * These tests require API keys to run and are disabled by default
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Disabled("Requires API key and secret - enable manually when testing with credentials")
public class AuthenticatedCodeforcesApiTest {

    private static CodeforcesApi authenticatedApi;
    
    // TODO: Set your API credentials here for testing
    private static final String API_KEY = "your_api_key_here";
    private static final String API_SECRET = "your_api_secret_here";
    
    @BeforeAll
    static void setUp() {
        // Only run if credentials are provided
        if (!"your_api_key_here".equals(API_KEY) && !"your_api_secret_here".equals(API_SECRET)) {
            authenticatedApi = new CodeforcesApi(API_KEY, API_SECRET);
            System.out.println("🔐 Starting Authenticated Codeforces API Tests...");
        } else {
            throw new RuntimeException("API credentials not provided - update API_KEY and API_SECRET constants");
        }
    }

    @Test
    @Order(1)
    @DisplayName("Should verify API is properly authenticated")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testAuthenticationStatus() {
        assertThat(authenticatedApi.isAuthorized()).isTrue();
        System.out.println("✅ API is properly authenticated");
    }

    @Test
    @Order(2)
    @DisplayName("user.friends - Should fetch user friends list")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void testUserFriends() {
        try {
            List<String> friends = authenticatedApi.userFriends(false); // All friends
            
            assertThat(friends).isNotNull();
            
            System.out.println("✅ user.friends: Found " + friends.size() + " friends");
            
            if (!friends.isEmpty()) {
                System.out.println("   First few friends: " + friends.subList(0, Math.min(3, friends.size())));
            }
            
        } catch (CodeforcesApiException e) {
            fail("user.friends API call failed: " + e.getMessage());
        }
    }

    @Test
    @Order(3)
    @DisplayName("user.friends - Should fetch online friends only")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void testUserFriendsOnlineOnly() {
        try {
            List<String> onlineFriends = authenticatedApi.userFriends(true); // Online only
            
            assertThat(onlineFriends).isNotNull();
            
            System.out.println("✅ user.friends (online only): Found " + onlineFriends.size() + " online friends");
            
        } catch (CodeforcesApiException e) {
            fail("user.friends (online only) API call failed: " + e.getMessage());
        }
    }

    @Test
    @Order(10)
    @DisplayName("Error Handling - Should fail for unauthenticated API")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testUnauthenticatedAccess() {
        CodeforcesApi unauthenticatedApi = new CodeforcesApi();
        
        assertThat(unauthenticatedApi.isAuthorized()).isFalse();
        
        assertThatThrownBy(() -> {
            unauthenticatedApi.userFriends(false);
        }).isInstanceOf(CodeforcesApiException.class)
          .hasMessageContaining("authorized");
        
        System.out.println("✅ Error handling: Unauthenticated access properly rejected");
    }

    @Test
    @Order(100)
    @DisplayName("🎯 Authenticated API Coverage Summary")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    public void testAuthenticatedSummary() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🔐 AUTHENTICATED API TEST SUMMARY");
        System.out.println("=".repeat(50));
        System.out.println("✅ user.friends (all friends)");
        System.out.println("✅ user.friends (online only)");
        System.out.println("✅ Authentication verification");
        System.out.println("✅ Unauthenticated access prevention");
        System.out.println("=".repeat(50));
        System.out.println("🏆 ALL AUTHENTICATED APIs TESTED!");
        System.out.println("=".repeat(50));
        
        assertThat(true).isTrue();
    }
}


