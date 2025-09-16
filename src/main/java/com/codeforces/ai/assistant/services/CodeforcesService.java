package com.codeforces.ai.assistant.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.User;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for interacting with Codeforces API
 * 
 * Provides high-level methods for common Codeforces operations
 * with proper error handling and logging.
 */
public class CodeforcesService {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeforcesService.class);
    
    private final CodeforcesApi codeforcesApi;
    
    public CodeforcesService(CodeforcesApi codeforcesApi) {
        this.codeforcesApi = codeforcesApi;
    }
    
    /**
     * Get detailed user information by handle
     * 
     * @param handle Codeforces user handle (username)
     * @return User information if found, empty if not found
     * @throws CodeforcesApiException if API call fails
     */
    public Optional<User> getUserInfo(String handle) throws CodeforcesApiException {
        logger.debug("Fetching user info for handle: {}", handle);
        
        try {
            List<User> users = codeforcesApi.userInfo(List.of(handle));
            
            if (users.isEmpty()) {
                logger.warn("No user found with handle: {}", handle);
                return Optional.empty();
            }
            
            User user = users.get(0);
            logger.debug("Successfully fetched user info for: {} (rating: {})", 
                handle, user.getRating());
            
            return Optional.of(user);
            
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch user info for handle '{}': {}", handle, e.getMessage());
            throw e;
        }
    }
    
    /**
     * Validates if a handle exists and is accessible
     * 
     * @param handle Codeforces user handle
     * @return true if handle exists and is accessible
     */
    public boolean isValidHandle(String handle) {
        try {
            return getUserInfo(handle).isPresent();
        } catch (CodeforcesApiException e) {
            logger.warn("Handle validation failed for '{}': {}", handle, e.getMessage());
            return false;
        }
    }
}
