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
    
    private int getRankOrder(String rank) {
        switch (rank) {
            case "Legendary Grandmaster": return 9;
            case "International Grandmaster": return 8;
            case "Grandmaster": return 7;
            case "International Master": return 6;
            case "Master": return 5;
            case "Candidate Master": return 4;
            case "Expert": return 3;
            case "Specialist": return 2;
            case "Pupil": return 1;
            default: return 0;
        }
    }
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent("❌ Error: " + errorMessage)),
            true
        );
    }
}
