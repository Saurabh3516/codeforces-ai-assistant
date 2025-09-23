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
import ru.covariance.codeforcesapi.entities.Contest;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

/**
 * MCP Tool for getting Codeforces contests list
 * 
 * This tool allows AI assistants to fetch list of contests (regular or gym)
 * with detailed information about each contest.
 */
public class GetContestsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetContestsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetContestsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_CONTESTS_TOOL_NAME,
                GET_CONTESTS_TOOL_DESCRIPTION,
                GET_CONTESTS_SCHEMA
        );

        logger.info("GetContestsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    /**
     * Handle the tool call to get contests
     */
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_contests request");
            
            try {
                // Parse and validate input
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                // Extract parameters
                Boolean gym = (Boolean) arguments.get(GYM);
                
                logger.debug("Fetching contests with gym filter: {}", gym);
                
                // Call service to get contests
                List<Contest> contests = codeforcesService.getContests(gym);
                
                if (contests.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("🔍 No contests found" + 
                                               (gym != null ? (gym ? " (gym contests)" : " (regular contests)") : ""))),
                        false
                    );
                }
                
                // Build comprehensive response
                String contestsResponse = buildContestsResponse(contests, gym);
                
                logger.info("Successfully retrieved {} contests", contests.size());
                
                return new CallToolResult(
                    List.of(new TextContent(contestsResponse)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch contests: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    /**
     * Build a comprehensive, formatted response with contest details
     */
    private String buildContestsResponse(List<Contest> contests, Boolean gym) {
        StringBuilder response = new StringBuilder();
        
        // Header
        response.append("# 🏆 Codeforces Contests\n\n");
        
        // Contest type info
        response.append("## Contest Information\n");
        if (gym == null) {
            response.append("**Type:** All contests (Regular + Gym)\n");
        } else if (gym) {
            response.append("**Type:** Gym contests only\n");
        } else {
            response.append("**Type:** Regular contests only\n");
        }
        response.append("**Total Contests:** ").append(contests.size()).append("\n\n");
        
        // Group contests by phase
        long upcomingCount = contests.stream().filter(c -> "BEFORE".equals(c.getPhase())).count();
        long runningCount = contests.stream().filter(c -> "CODING".equals(c.getPhase())).count();
        long finishedCount = contests.stream().filter(c -> "FINISHED".equals(c.getPhase())).count();
        
        response.append("## Contest Status Summary\n");
        response.append("- 🔜 **Upcoming:** ").append(upcomingCount).append(" contests\n");
        response.append("- 🏃 **Running:** ").append(runningCount).append(" contests\n");
        response.append("- ✅ **Finished:** ").append(finishedCount).append(" contests\n\n");
        
        // Show recent/upcoming contests (limit to first 20 for readability)
        int displayLimit = Math.min(contests.size(), 20);
        response.append("## Recent/Upcoming Contests (Top ").append(displayLimit).append(")\n\n");
        
        for (int i = 0; i < displayLimit; i++) {
            Contest contest = contests.get(i);
            response.append("### ").append(i + 1).append(". ").append(contest.getName()).append("\n");
            
            // Contest ID and basic info
            response.append("- **Contest ID:** ").append(contest.getId()).append("\n");
            
            // Phase with emoji
            String phaseEmoji = getPhaseEmoji(contest.getPhase());
            response.append("- **Status:** ").append(phaseEmoji).append(" ").append(contest.getPhase()).append("\n");
            
            // Contest type
            if (contest.getType() != null) {
                response.append("- **Type:** ").append(contest.getType()).append("\n");
            }
            
            // Duration
            if (contest.getDurationSeconds() > 0) {
                long hours = contest.getDurationSeconds() / 3600;
                long minutes = (contest.getDurationSeconds() % 3600) / 60;
                response.append("- **Duration:** ").append(hours).append("h ").append(minutes).append("m\n");
            }
            
            // Start time
            if (contest.getStartTimeSeconds() != null && contest.getStartTimeSeconds() > 0) {
                String startTime = formatTimestamp(contest.getStartTimeSeconds());
                response.append("- **Start Time:** ").append(startTime).append("\n");
            }
            
            // Difficulty
            if (contest.getDifficulty() != null && contest.getDifficulty() > 0) {
                String difficultyStars = "⭐".repeat(contest.getDifficulty());
                response.append("- **Difficulty:** ").append(difficultyStars).append(" (").append(contest.getDifficulty()).append("/5)\n");
            }
            
            // Prepared by
            if (contest.getPreparedBy() != null && !contest.getPreparedBy().isEmpty()) {
                response.append("- **Prepared by:** ").append(contest.getPreparedBy()).append("\n");
            }
            
            // Contest URL
            response.append("- **URL:** https://codeforces.com/contest/").append(contest.getId()).append("\n");
            
            // Frozen status
            if (contest.isFrozen()) {
                response.append("- **Status:** 🧊 Standings frozen\n");
            }
            
            response.append("\n");
        }
        
        // Footer with additional info
        if (contests.size() > displayLimit) {
            response.append("---\n");
            response.append("📝 **Note:** Showing first ").append(displayLimit).append(" contests out of ")
                    .append(contests.size()).append(" total contests\n");
        }
        
        response.append("🔄 **Tip:** Use gym=true for gym contests, gym=false for regular contests, or omit for all contests");
        
        return response.toString();
    }
    
    /**
     * Get emoji for contest phase
     */
    private String getPhaseEmoji(String phase) {
        if (phase == null) return "❓";
        
        switch (phase.toUpperCase()) {
            case "BEFORE": return "🔜";
            case "CODING": return "🏃";
            case "PENDING_SYSTEM_TEST": return "⏳";
            case "SYSTEM_TEST": return "🔍";
            case "FINISHED": return "✅";
            default: return "❓";
        }
    }
    
    /**
     * Format timestamp to human-readable format
     */
    private String formatTimestamp(int timestampSeconds) {
        try {
            Instant instant = Instant.ofEpochSecond(timestampSeconds);
            return instant.atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss UTC"));
        } catch (Exception e) {
            return "Invalid timestamp";
        }
    }
    
    /**
     * Create an error result for tool responses
     */
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent("❌ Error: " + errorMessage)),
            true
        );
    }
}
