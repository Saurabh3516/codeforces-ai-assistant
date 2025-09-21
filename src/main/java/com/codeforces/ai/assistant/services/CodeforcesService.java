package com.codeforces.ai.assistant.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.Problem;
import ru.covariance.codeforcesapi.entities.Problemset;
import ru.covariance.codeforcesapi.entities.Submission;
import ru.covariance.codeforcesapi.entities.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.codeforces.ai.assistant.constants.Constants.DEFAULT_MAX_RATING;
import static com.codeforces.ai.assistant.constants.Constants.DEFAULT_MIN_RATING;
import static java.util.stream.Collectors.toList;

/**
 * Service layer for interacting with Codeforces API
 * <p>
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

    public List<Problem> getProblemSet(List<String> tags, Integer minRating, Integer maxRating, int limit) throws CodeforcesApiException {
        Problemset problemSet = null;
        try {
            problemSet = codeforcesApi.problemsetProblems(tags, null);
        } catch (CodeforcesApiException codeforcesApiException) {
            logger.error("Failed to fetch the problems", codeforcesApiException);
            throw codeforcesApiException;
        }

        List<Problem> problems = problemSet.getProblems().stream()
                .filter(p -> isInRequiredRange(p.getRating(), minRating, maxRating))
                .collect(toList());
        Collections.shuffle(problems);

        // Return random subset
        return problems.stream()
                .limit(limit)
                .collect(toList());
    }

    private boolean isInRequiredRange(int problemRating, Integer minRating, Integer maxRating) {
        minRating = minRating != null ? minRating : DEFAULT_MIN_RATING;
        maxRating = maxRating != null ? maxRating : DEFAULT_MAX_RATING;
        return problemRating >= minRating && problemRating <= maxRating;
    }

    /**
     * Get user submissions with pagination support
     * 
     * @param handle Codeforces user handle (username)
     * @param from 1-based index of the first submission to return (optional)
     * @param count Number of submissions to return (optional, default handled by API)
     * @return List of user submissions sorted in decreasing order of submission id
     * @throws CodeforcesApiException if API call fails
     */
    public List<Submission> getUserSubmissions(String handle, Integer from, Integer count) throws CodeforcesApiException {
        logger.debug("Fetching submissions for handle: {}, from: {}, count: {}", handle, from, count);
        
        try {
            List<Submission> submissions = codeforcesApi.userStatus(handle, from, count);
            
            logger.debug("Successfully fetched {} submissions for handle: {}", submissions.size(), handle);
            
            return submissions;
            
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch submissions for handle '{}': {}", handle, e.getMessage());
            throw e;
        }
    }
}
