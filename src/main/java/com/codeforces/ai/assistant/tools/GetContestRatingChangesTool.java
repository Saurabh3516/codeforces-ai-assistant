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

public class GetContestRatingChangesTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetContestRatingChangesTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetContestRatingChangesTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_CONTEST_RATING_CHANGES_TOOL_NAME,
                GET_CONTEST_RATING_CHANGES_TOOL_DESCRIPTION,
                GET_CONTEST_RATING_CHANGES_SCHEMA
        );

        logger.info("GetContestRatingChangesTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_contest_rating_changes request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                Integer contestId = (Integer) arguments.get(CONTEST_ID);
                if (contestId == null) {
                    return createErrorResult("Contest ID is required");
                }
                
                logger.debug("Fetching rating changes for contest: {}", contestId);
                
                List<RatingChange> ratingChanges = codeforcesService.getContestRatingChanges(contestId);
                
                if (ratingChanges.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("📊 No rating changes found for contest " + contestId + " (contest may not be rated or not finished yet)")),
                        false
                    );
                }
                
                String response = buildRatingChangesResponse(ratingChanges, contestId);
                
                logger.info("Successfully retrieved {} rating changes for contest: {}", ratingChanges.size(), contestId);
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch contest rating changes: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildRatingChangesResponse(List<RatingChange> ratingChanges, Integer contestId) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 📈 Contest Rating Changes\n\n");
        
        response.append("## Contest Information\n");
        response.append("**Contest ID:** ").append(contestId).append("\n");
        if (!ratingChanges.isEmpty() && ratingChanges.get(0).getContestName() != null) {
            response.append("**Contest Name:** ").append(ratingChanges.get(0).getContestName()).append("\n");
        }
        response.append("**Total Participants:** ").append(ratingChanges.size()).append("\n\n");
        
        // Statistics
        long positiveChanges = ratingChanges.stream().mapToLong(rc -> rc.getNewRating() - rc.getOldRating()).filter(delta -> delta > 0).count();
        long negativeChanges = ratingChanges.stream().mapToLong(rc -> rc.getNewRating() - rc.getOldRating()).filter(delta -> delta < 0).count();
        long noChanges = ratingChanges.size() - positiveChanges - negativeChanges;
        
        response.append("## 📊 Rating Change Statistics\n");
        response.append("- 📈 **Rating Increased:** ").append(positiveChanges).append(" participants\n");
        response.append("- 📉 **Rating Decreased:** ").append(negativeChanges).append(" participants\n");
        response.append("- ➡️ **No Change:** ").append(noChanges).append(" participants\n\n");
        
        // Top rating changes
        response.append("## 🏆 Top Rating Changes\n\n");
        
        ratingChanges.sort((a, b) -> Integer.compare(b.getNewRating() - b.getOldRating(), a.getNewRating() - a.getOldRating()));
        
        int displayCount = Math.min(ratingChanges.size(), 15);
        for (int i = 0; i < displayCount; i++) {
            RatingChange change = ratingChanges.get(i);
            int delta = change.getNewRating() - change.getOldRating();
            
            response.append("### ").append(i + 1).append(". ").append(change.getHandle()).append("\n");
            
            String deltaEmoji = delta > 0 ? "📈" : delta < 0 ? "📉" : "➡️";
            String deltaSign = delta > 0 ? "+" : "";
            
            response.append("- **Rating Change:** ").append(change.getOldRating()).append(" → ")
                    .append(change.getNewRating()).append(" (").append(deltaEmoji).append(" ")
                    .append(deltaSign).append(delta).append(")\n");
            
            response.append("- **Rank:** ").append(change.getRank()).append("\n");
            response.append("- **New Rank:** ").append(getRank(change.getNewRating())).append("\n\n");
        }
        
        response.append("---\n");
        response.append("🔗 **Contest URL:** https://codeforces.com/contest/").append(contestId);
        
        return response.toString();
    }
    
    private String getRank(int rating) {
        if (rating >= 3000) return "Legendary Grandmaster";
        if (rating >= 2600) return "International Grandmaster";
        if (rating >= 2400) return "Grandmaster";
        if (rating >= 2300) return "International Master";
        if (rating >= 2100) return "Master";
        if (rating >= 1900) return "Candidate Master";
        if (rating >= 1600) return "Expert";
        if (rating >= 1400) return "Specialist";
        if (rating >= 1200) return "Pupil";
        return "Newbie";
    }
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent("❌ Error: " + errorMessage)),
            true
        );
    }
}
