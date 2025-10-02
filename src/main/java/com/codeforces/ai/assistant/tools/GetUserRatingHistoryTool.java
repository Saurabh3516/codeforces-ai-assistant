package com.codeforces.ai.assistant.tools;

import com.codeforces.ai.assistant.services.CodeforcesService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpAsyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.RatingChange;

import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class GetUserRatingHistoryTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetUserRatingHistoryTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetUserRatingHistoryTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_USER_RATING_HISTORY_TOOL_NAME,
                GET_USER_RATING_HISTORY_TOOL_DESCRIPTION,
                GET_USER_RATING_HISTORY_SCHEMA
        );

        logger.info("GetUserRatingHistoryTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_user_rating_history request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                String handle = (String) arguments.get(HANDLE);
                if (handle == null || handle.trim().isEmpty()) {
                    return createErrorResult("Handle is required and cannot be empty");
                }
                
                handle = handle.trim();
                logger.debug("Fetching rating history for handle: {}", handle);
                
                List<RatingChange> ratingHistory = codeforcesService.getUserRatingHistory(handle);
                
                if (ratingHistory.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("📊 No rating history found for user: " + handle + " (user may not have participated in rated contests)")),
                        false
                    );
                }
                
                String response = buildRatingHistoryResponse(ratingHistory, handle);
                
                logger.info("Successfully retrieved {} rating changes for user: {}", ratingHistory.size(), handle);
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch user rating history: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildRatingHistoryResponse(List<RatingChange> ratingHistory, String handle) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 📈 Rating History for ").append(handle).append("\n\n");
        
        // Summary statistics
        RatingChange latest = ratingHistory.get(ratingHistory.size() - 1);
        RatingChange first = ratingHistory.get(0);
        
        int currentRating = latest.getNewRating();
        int maxRating = ratingHistory.stream().mapToInt(RatingChange::getNewRating).max().orElse(0);
        int minRating = ratingHistory.stream().mapToInt(RatingChange::getNewRating).min().orElse(0);
        
        response.append("## 📊 Rating Summary\n");
        response.append("**Current Rating:** ").append(currentRating).append(" (").append(getRank(currentRating)).append(")\n");
        response.append("**Max Rating:** ").append(maxRating).append(" (").append(getRank(maxRating)).append(")\n");
        response.append("**Min Rating:** ").append(minRating).append("\n");
        response.append("**Total Contests:** ").append(ratingHistory.size()).append("\n");
        response.append("**Rating Change:** ").append(currentRating - first.getOldRating()).append(" (from first contest)\n\n");
        
        // Recent contests (last 10)
        int displayCount = Math.min(ratingHistory.size(), 10);
        response.append("## 🏆 Recent Contests (Last ").append(displayCount).append(")\n\n");
        
        for (int i = ratingHistory.size() - displayCount; i < ratingHistory.size(); i++) {
            RatingChange change = ratingHistory.get(i);
            response.append("### ").append(i + 1).append(". Contest ").append(change.getContestId()).append("\n");
            
            // Rating change with emoji
            int delta = change.getNewRating() - change.getOldRating();
            String deltaEmoji = delta > 0 ? "📈" : delta < 0 ? "📉" : "➡️";
            String deltaSign = delta > 0 ? "+" : "";
            
            response.append("- **Rating Change:** ").append(change.getOldRating()).append(" → ")
                    .append(change.getNewRating()).append(" (").append(deltaEmoji).append(" ")
                    .append(deltaSign).append(delta).append(")\n");
            
            response.append("- **Rank:** ").append(change.getRank()).append(" / participants\n");
            
            if (change.getContestName() != null) {
                response.append("- **Contest:** ").append(change.getContestName()).append("\n");
            }
            
            response.append("- **URL:** https://codeforces.com/contest/").append(change.getContestId()).append("\n\n");
        }
        
        response.append("---\n");
        response.append("📊 **Note:** Showing last ").append(displayCount).append(" contests out of ")
                .append(ratingHistory.size()).append(" total rated contests");
        
        return response.toString();
    }
    
    private String getRank(int rating) {
        if (rating >= LEGENDARY_GRANDMASTER_RATING) return RANK_LEGENDARY_GRANDMASTER;
        if (rating >= INTERNATIONAL_GRANDMASTER_RATING) return RANK_INTERNATIONAL_GRANDMASTER;
        if (rating >= GRANDMASTER_RATING) return RANK_GRANDMASTER;
        if (rating >= INTERNATIONAL_MASTER_RATING) return RANK_INTERNATIONAL_MASTER;
        if (rating >= MASTER_RATING) return RANK_MASTER;
        if (rating >= CANDIDATE_MASTER_RATING) return RANK_CANDIDATE_MASTER;
        if (rating >= EXPERT_RATING) return RANK_EXPERT;
        if (rating >= SPECIALIST_RATING) return RANK_SPECIALIST;
        if (rating >= PUPIL_RATING) return RANK_PUPIL;
        return RANK_NEWBIE;
    }
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent(ERROR_PREFIX + errorMessage)),
            true
        );
    }
}
