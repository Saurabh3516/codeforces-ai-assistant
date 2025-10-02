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
import ru.covariance.codeforcesapi.entities.User;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class GetRatedUsersTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetRatedUsersTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetRatedUsersTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_RATED_USERS_TOOL_NAME,
                GET_RATED_USERS_TOOL_DESCRIPTION,
                GET_RATED_USERS_SCHEMA
        );

        logger.info("GetRatedUsersTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_rated_users request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                Boolean activeOnly = (Boolean) arguments.get(ACTIVE_ONLY);
                if (activeOnly == null) {
                    activeOnly = false; // Default to all users
                }
                
                logger.debug("Fetching rated users, activeOnly: {}", activeOnly);
                
                List<User> users = codeforcesService.getRatedUsers(activeOnly);
                
                if (users.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("👥 No rated users found")),
                        false
                    );
                }
                
                String response = buildRatedUsersResponse(users, activeOnly);
                
                logger.info("Successfully retrieved {} rated users", users.size());
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch rated users: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildRatedUsersResponse(List<User> users, Boolean activeOnly) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 👥 Rated Users List\n\n");
        
        response.append("## User Statistics\n");
        response.append("**Filter:** ").append(activeOnly ? "Active users only (last month)" : "All rated users").append("\n");
        response.append("**Total Users:** ").append(users.size()).append("\n\n");
        
        // Rating distribution
        Map<String, Long> rankDistribution = users.stream()
                .collect(Collectors.groupingBy(
                    user -> getRank(user.getRating()),
                    Collectors.counting()
                ));
        
        response.append("## 📊 Rating Distribution\n");
        rankDistribution.entrySet().stream()
                .sorted((a, b) -> getRankOrder(b.getKey()) - getRankOrder(a.getKey()))
                .forEach(entry -> {
                    response.append("- **").append(entry.getKey()).append(":** ").append(entry.getValue()).append(" users\n");
                });
        response.append("\n");
        
        // Top users
        response.append("## 🏆 Top Rated Users\n\n");
        
        users.sort((a, b) -> Integer.compare(b.getRating(), a.getRating()));
        
        int displayCount = Math.min(users.size(), 20);
        for (int i = 0; i < displayCount; i++) {
            User user = users.get(i);
            response.append("### ").append(i + 1).append(". ").append(user.getHandle()).append("\n");
            
            response.append("- **Rating:** ").append(user.getRating()).append(" (").append(getRank(user.getRating())).append(")\n");
            
            if (user.getMaxRating() > user.getRating()) {
                response.append("- **Max Rating:** ").append(user.getMaxRating()).append(" (").append(getRank(user.getMaxRating())).append(")\n");
            }
            
            if (user.getCountry() != null && !user.getCountry().isEmpty()) {
                response.append("- **Country:** ").append(user.getCountry()).append("\n");
            }
            
            if (user.getOrganization() != null && !user.getOrganization().isEmpty()) {
                response.append("- **Organization:** ").append(user.getOrganization()).append("\n");
            }
            
            response.append("- **Profile:** https://codeforces.com/profile/").append(user.getHandle()).append("\n\n");
        }
        
        if (users.size() > displayCount) {
            response.append("*Showing top ").append(displayCount).append(" out of ").append(users.size()).append(" users*\n");
        }
        
        response.append("---\n");
        response.append("📊 **Note:** Users are sorted by current rating in descending order");
        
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
    
    private int getRankOrder(String rank) {
        switch (rank) {
            case RANK_LEGENDARY_GRANDMASTER: return 9;
            case RANK_INTERNATIONAL_GRANDMASTER: return 8;
            case RANK_GRANDMASTER: return 7;
            case RANK_INTERNATIONAL_MASTER: return 6;
            case RANK_MASTER: return 5;
            case RANK_CANDIDATE_MASTER: return 4;
            case RANK_EXPERT: return 3;
            case RANK_SPECIALIST: return 2;
            case RANK_PUPIL: return 1;
            default: return 0;
        }
    }
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent(ERROR_PREFIX + errorMessage)),
            true
        );
    }
}
