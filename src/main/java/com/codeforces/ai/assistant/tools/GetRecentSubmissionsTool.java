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

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class GetRecentSubmissionsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetRecentSubmissionsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetRecentSubmissionsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_RECENT_SUBMISSIONS_TOOL_NAME,
                GET_RECENT_SUBMISSIONS_TOOL_DESCRIPTION,
                GET_RECENT_SUBMISSIONS_SCHEMA
        );

        logger.info("GetRecentSubmissionsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_recent_submissions request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                Integer count = (Integer) arguments.get(COUNT);
                if (count == null) {
                    count = 10; // Default count
                }
                
                String problemsetName = (String) arguments.get(PROBLEMSET_NAME);
                
                logger.debug("Fetching recent submissions, count: {}, problemsetName: {}", count, problemsetName);
                
                List<Submission> submissions = codeforcesService.getRecentSubmissions(count, problemsetName);
                
                if (submissions.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("📝 No recent submissions found" + 
                                               (problemsetName != null ? " for problemset: " + problemsetName : ""))),
                        false
                    );
                }
                
                String response = buildRecentSubmissionsResponse(submissions, count, problemsetName);
                
                logger.info("Successfully retrieved {} recent submissions", submissions.size());
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch recent submissions: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildRecentSubmissionsResponse(List<Submission> submissions, Integer count, String problemsetName) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 📝 Recent Submissions\n\n");
        
        response.append("## Submission Information\n");
        response.append("**Requested Count:** ").append(count).append("\n");
        response.append("**Retrieved:** ").append(submissions.size()).append(" submissions\n");
        if (problemsetName != null) {
            response.append("**Problemset:** ").append(problemsetName).append("\n");
        }
        response.append("\n");
        
        response.append("## 🕒 Latest Submissions\n\n");
        
        for (int i = 0; i < submissions.size(); i++) {
            Submission submission = submissions.get(i);
            response.append("### ").append(i + 1).append(". Submission #").append(submission.getId()).append("\n");
            
            // Author
            if (submission.getAuthor() != null && submission.getAuthor().getMembers() != null && !submission.getAuthor().getMembers().isEmpty()) {
                response.append("- **Author:** ").append(submission.getAuthor().getMembers().get(0).getHandle()).append("\n");
            }
            
            // Problem
            if (submission.getProblem() != null) {
                response.append("- **Problem:** ");
                if (submission.getProblem().getContestId() > 0) {
                    response.append(submission.getProblem().getContestId()).append(submission.getProblem().getIndex()).append(" - ");
                }
                response.append(submission.getProblem().getName()).append("\n");
                
                if (submission.getProblem().getRating() > 0) {
                    response.append("- **Problem Rating:** ").append(submission.getProblem().getRating()).append("\n");
                }
            }
            
            // Verdict
            if (submission.getVerdict() != null) {
                String verdictEmoji = getVerdictEmoji(submission.getVerdict());
                response.append("- **Verdict:** ").append(verdictEmoji).append(" ").append(submission.getVerdict()).append("\n");
            }
            
            // Language
            if (submission.getProgrammingLanguage() != null) {
                response.append("- **Language:** ").append(submission.getProgrammingLanguage()).append("\n");
            }
            
            // Time
            if (submission.getCreationTimeSeconds() > 0) {
                String timeStr = formatTimestamp(submission.getCreationTimeSeconds());
                response.append("- **Submitted:** ").append(timeStr).append("\n");
            }
            
            // Performance
            if (submission.getTimeConsumedMillis() > 0) {
                response.append("- **Time:** ").append(submission.getTimeConsumedMillis()).append(" ms");
                if (submission.getMemoryConsumedBytes() > 0) {
                    long memoryMB = submission.getMemoryConsumedBytes() / (1024 * 1024);
                    response.append(", **Memory:** ").append(memoryMB).append(" MB");
                }
                response.append("\n");
            }
            
            response.append("\n");
        }
        
        response.append("---\n");
        response.append("🔄 **Note:** Submissions are sorted by submission ID in decreasing order (most recent first)");
        
        return response.toString();
    }
    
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
            default: return "❓";
        }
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
