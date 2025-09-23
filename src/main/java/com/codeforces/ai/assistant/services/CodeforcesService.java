package com.codeforces.ai.assistant.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.*;

import java.util.stream.Collectors;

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

    /**
     * Get list of contests (regular or gym)
     * 
     * @param gym If true, returns gym contests. If false, returns regular contests. If null, returns all contests.
     * @return List of contests
     * @throws CodeforcesApiException if API call fails
     */
    public List<Contest> getContests(Boolean gym) throws CodeforcesApiException {
        logger.debug("Fetching contests with gym filter: {}", gym);
        
        try {
            List<Contest> contests = codeforcesApi.contestList(gym);
            
            logger.debug("Successfully fetched {} contests", contests.size());
            
            return contests;
            
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch contests: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get contest standings/leaderboard
     */
    public ContestStandings getContestStandings(int contestId, Integer from, Integer count, 
                                               List<String> handles, Integer room, Boolean showUnofficial) throws CodeforcesApiException {
        logger.debug("Fetching contest standings for contest: {}", contestId);
        
        try {
            return codeforcesApi.contestStanding(contestId, from, count, handles, room, showUnofficial);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch contest standings: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get contest submissions
     */
    public List<Submission> getContestSubmissions(int contestId, String handle, Integer from, Integer count) throws CodeforcesApiException {
        logger.debug("Fetching contest submissions for contest: {}, handle: {}", contestId, handle);
        
        try {
            return codeforcesApi.contestStatus(contestId, handle, from, count);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch contest submissions: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get contest rating changes
     */
    public List<RatingChange> getContestRatingChanges(int contestId) throws CodeforcesApiException {
        logger.debug("Fetching rating changes for contest: {}", contestId);
        
        try {
            return codeforcesApi.contestRatingChanges(contestId);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch contest rating changes: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get user rating history
     */
    public List<RatingChange> getUserRatingHistory(String handle) throws CodeforcesApiException {
        logger.debug("Fetching rating history for handle: {}", handle);
        
        try {
            return codeforcesApi.userRating(handle);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch user rating history: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get list of rated users
     */
    public List<User> getRatedUsers(boolean activeOnly) throws CodeforcesApiException {
        logger.debug("Fetching rated users, activeOnly: {}", activeOnly);
        
        try {
            return codeforcesApi.userRatedList(activeOnly);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch rated users: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get recent submissions across platform
     */
    public List<Submission> getRecentSubmissions(int count, String problemsetName) throws CodeforcesApiException {
        logger.debug("Fetching recent submissions, count: {}, problemsetName: {}", count, problemsetName);
        
        try {
            return codeforcesApi.problemsetRecentStatus(count, problemsetName);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch recent submissions: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get recent actions on platform
     */
    public List<RecentAction> getRecentActions(int maxCount) throws CodeforcesApiException {
        logger.debug("Fetching recent actions, maxCount: {}", maxCount);
        
        try {
            return codeforcesApi.recentActions(maxCount);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch recent actions: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Get user blog entries
     */
    public List<BlogEntry> getUserBlogs(String handle) throws CodeforcesApiException {
        logger.debug("Fetching blog entries for handle: {}", handle);
        
        try {
            return codeforcesApi.userBlogEntries(handle);
        } catch (CodeforcesApiException e) {
            logger.error("Failed to fetch user blog entries: {}", e.getMessage());
            throw e;
        }
    }
}
