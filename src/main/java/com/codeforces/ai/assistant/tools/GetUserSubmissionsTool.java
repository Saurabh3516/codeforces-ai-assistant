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
import ru.covariance.codeforcesapi.entities.Submission;

import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

/**
 * MCP Tool for getting user submissions from Codeforces
 * 
 * This tool allows AI assistants to fetch submissions of a specific user
 * with pagination support for better performance and user experience.
 */
public class GetUserSubmissionsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetUserSubmissionsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetUserSubmissionsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_USER_SUBMISSIONS_TOOL_NAME,
                GET_USER_SUBMISSIONS_TOOL_DESCRIPTION,
                GET_USER_SUBMISSIONS_SCHEMA
        );

        logger.info("GetUserSubmissionsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    /**
     * Handle the tool call to get user submissions
     */
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_user_submissions request");
            
            try {
                // Parse and validate input
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                // Extract parameters
                String handle = (String) arguments.get(HANDLE);
                Integer from = (Integer) arguments.get(FROM);
                Integer count = (Integer) arguments.get(COUNT);
                
                // Validate required parameter
                if (handle == null || handle.trim().isEmpty()) {
                    return createErrorResult("Handle is required and cannot be empty");
                }
                
                handle = handle.trim();
                logger.debug("Fetching submissions for handle: {}, from: {}, count: {}", 
                           handle, from, count);
                
                // Call service to get submissions
                List<Submission> submissions = codeforcesService.getUserSubmissions(handle, from, count);
                
                if (submissions.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("🔍 No submissions found for user: " + handle + 
                                               (from != null ? " starting from position " + from : ""))),
                        false
                    );
                }
                
                // Build comprehensive response
                String submissionsResponse = buildSubmissionsResponse(submissions, handle, from, count);
                
                logger.info("Successfully retrieved {} submissions for user: {}", submissions.size(), handle);
                
                return new CallToolResult(
                    List.of(new TextContent(submissionsResponse)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch user submissions: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    /**
     * Build a comprehensive, formatted response with submission details
     */
    private String buildSubmissionsResponse(List<Submission> submissions, String handle, Integer from, Integer count) {
        StringBuilder response = new StringBuilder();
        
        // Header with user info
        response.append("# Codeforces User Submissions\n\n");
        
        // User and pagination info
        response.append("## User Information\n");
        response.append("**Handle:** ").append(handle).append("\n");
        response.append("**Total Submissions Retrieved:** ").append(submissions.size()).append("\n");
        if (from != null) {
            response.append("**Starting From:** Position ").append(from).append("\n");
        }
        if (count != null) {
            response.append("**Requested Count:** ").append(count).append("\n");
        }
        response.append("\n");
        
        // Submissions list
        response.append("## Recent Submissions\n\n");
        
        for (int i = 0; i < submissions.size(); i++) {
            Submission submission = submissions.get(i);
            response.append("### ").append(i + 1).append(". Submission #").append(submission.getId()).append("\n");
            
            // Problem details
            if (submission.getProblem() != null) {
                response.append("- **Problem:** ").append(submission.getProblem().getName());
                if (submission.getProblem().getContestId() > 0) {
                    response.append(" (").append(submission.getProblem().getContestId())
                            .append(submission.getProblem().getIndex()).append(")");
                }
                response.append("\n");
                
                if (submission.getProblem().getRating() > 0) {
                    response.append("- **Problem Rating:** ").append(submission.getProblem().getRating()).append("\n");
                }
            }
            
            // Submission details
            if (submission.getVerdict() != null) {
                String verdict = submission.getVerdict();
                String verdictEmoji = getVerdictEmoji(verdict);
                response.append("- **Verdict:** ").append(verdictEmoji).append(" ").append(verdict).append("\n");
            }
            
            if (submission.getProgrammingLanguage() != null) {
                response.append("- **Language:** ").append(submission.getProgrammingLanguage()).append("\n");
            }
            
            // Time and memory
            if (submission.getTimeConsumedMillis() > 0) {
                response.append("- **Time:** ").append(submission.getTimeConsumedMillis()).append(" ms\n");
            }
            
            if (submission.getMemoryConsumedBytes() > 0) {
                long memoryMB = submission.getMemoryConsumedBytes() / (1024 * 1024);
                response.append("- **Memory:** ").append(memoryMB).append(" MB\n");
            }
            
            // Submission time
            if (submission.getCreationTimeSeconds() > 0) {
                response.append("- **Submitted:** ").append(
                    java.time.Instant.ofEpochSecond(submission.getCreationTimeSeconds())
                        .toString().replace("T", " ").replace("Z", " UTC")
                ).append("\n");
            }
            
            // Problem URL if available
            if (submission.getProblem() != null && submission.getProblem().getContestId() > 0) {
                response.append("- **Problem URL:** https://codeforces.com/contest/")
                        .append(submission.getProblem().getContestId())
                        .append("/problem/")
                        .append(submission.getProblem().getIndex())
                        .append("\n");
            }
            
            response.append("\n");
        }
        
        response.append("---\n");
        response.append("📊 **Note:** Submissions are sorted by submission ID in decreasing order (most recent first)\n");
        response.append("🔄 **Pagination:** Use 'from' and 'count' parameters to get more submissions");
        
        return response.toString();
    }
    
    /**
     * Get emoji for submission verdict
     */
    private String getVerdictEmoji(String verdict) {
        if (verdict == null) return "❓";
        
        switch (verdict.toUpperCase()) {
            case "OK": return "✅";
            case "WRONG_ANSWER": return "❌";
            case "TIME_LIMIT_EXCEEDED": return "⏰";
            case "MEMORY_LIMIT_EXCEEDED": return "💾";
            case "COMPILATION_ERROR": return "🔧";
            case "RUNTIME_ERROR": return "💥";
            case "PRESENTATION_ERROR": return "📝";
            case "PARTIAL": return "🟡";
            case "FAILED": return "❌";
            case "TESTING": return "🔄";
            case "CHALLENGED": return "⚔️";
            case "SKIPPED": return "⏭️";
            default: return "❓";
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
