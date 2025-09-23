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
import ru.covariance.codeforcesapi.entities.RecentAction;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class GetRecentActionsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetRecentActionsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetRecentActionsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_RECENT_ACTIONS_TOOL_NAME,
                GET_RECENT_ACTIONS_TOOL_DESCRIPTION,
                GET_RECENT_ACTIONS_SCHEMA
        );

        logger.info("GetRecentActionsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_recent_actions request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                Integer maxCount = (Integer) arguments.get(MAX_COUNT);
                if (maxCount == null) {
                    maxCount = 20; // Default count
                }
                
                logger.debug("Fetching recent actions, maxCount: {}", maxCount);
                
                List<RecentAction> actions = codeforcesService.getRecentActions(maxCount);
                
                if (actions.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("🔄 No recent actions found")),
                        false
                    );
                }
                
                String response = buildRecentActionsResponse(actions, maxCount);
                
                logger.info("Successfully retrieved {} recent actions", actions.size());
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch recent actions: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildRecentActionsResponse(List<RecentAction> actions, Integer maxCount) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 🔄 Recent Platform Actions\n\n");
        
        response.append("## Activity Information\n");
        response.append("**Requested Count:** ").append(maxCount).append("\n");
        response.append("**Retrieved:** ").append(actions.size()).append(" actions\n\n");
        
        response.append("## 📊 Latest Activities\n\n");
        
        for (int i = 0; i < actions.size(); i++) {
            RecentAction action = actions.get(i);
            response.append("### ").append(i + 1).append(". Recent Activity\n");
            
            // Blog entry info
            if (action.getBlogEntry() != null) {
                response.append("- **Type:** 📝 Blog Entry\n");
                response.append("- **Title:** ").append(action.getBlogEntry().getTitle()).append("\n");
                if (action.getBlogEntry().getAuthorHandle() != null) {
                    response.append("- **Author:** ").append(action.getBlogEntry().getAuthorHandle()).append("\n");
                }
                if (action.getBlogEntry().getRating() != 0) {
                    String ratingEmoji = action.getBlogEntry().getRating() > 0 ? "👍" : "👎";
                    response.append("- **Rating:** ").append(ratingEmoji).append(" ").append(action.getBlogEntry().getRating()).append("\n");
                }
                response.append("- **URL:** https://codeforces.com/blog/entry/").append(action.getBlogEntry().getId()).append("\n");
            }
            
            // Comment info
            if (action.getComment() != null) {
                response.append("- **Type:** 💬 Comment\n");
                response.append("- **Comment ID:** ").append(action.getComment().getId()).append("\n");
                if (action.getComment().getCommentatorHandle() != null) {
                    response.append("- **Commentator:** ").append(action.getComment().getCommentatorHandle()).append("\n");
                }
                if (action.getComment().getRating() != 0) {
                    String ratingEmoji = action.getComment().getRating() > 0 ? "👍" : "👎";
                    response.append("- **Rating:** ").append(ratingEmoji).append(" ").append(action.getComment().getRating()).append("\n");
                }
            }
            
            // Time
            if (action.getTimeSeconds() > 0) {
                String timeStr = formatTimestamp(action.getTimeSeconds());
                response.append("- **Time:** ").append(timeStr).append("\n");
            }
            
            response.append("\n");
        }
        
        response.append("---\n");
        response.append("🕒 **Note:** Actions are sorted by time in descending order (most recent first)");
        
        return response.toString();
    }
    
    
    private String formatTimestamp(int timestampSeconds) {
        try {
            Instant instant = Instant.ofEpochSecond(timestampSeconds);
            return instant.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss UTC"));
        } catch (Exception e) {
            return "Invalid timestamp";
        }
    }
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent("❌ Error: " + errorMessage)),
            true
        );
    }
}
