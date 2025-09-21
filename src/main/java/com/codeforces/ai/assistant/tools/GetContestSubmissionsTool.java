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

public class GetContestSubmissionsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetContestSubmissionsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetContestSubmissionsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_CONTEST_SUBMISSIONS_TOOL_NAME,
                GET_CONTEST_SUBMISSIONS_TOOL_DESCRIPTION,
                GET_CONTEST_SUBMISSIONS_SCHEMA
        );

        logger.info("GetContestSubmissionsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_contest_submissions request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                Integer contestId = (Integer) arguments.get(CONTEST_ID);
                if (contestId == null) {
                    return createErrorResult("Contest ID is required");
                }
                
                String handle = (String) arguments.get(HANDLE);
                Integer from = (Integer) arguments.get(FROM);
                Integer count = (Integer) arguments.get(COUNT);
                
                logger.debug("Fetching contest submissions for contest: {}, handle: {}", contestId, handle);
                
                List<Submission> submissions = codeforcesService.getContestSubmissions(contestId, handle, from, count);
                
                if (submissions.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("🔍 No submissions found for contest " + contestId + 
                                               (handle != null ? " by user " + handle : ""))),
                        false
                    );
                }
                
                String response = buildSubmissionsResponse(submissions, contestId, handle);
                
                logger.info("Successfully retrieved {} submissions for contest: {}", submissions.size(), contestId);
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch contest submissions: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildSubmissionsResponse(List<Submission> submissions, Integer contestId, String handle) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 📝 Contest Submissions\n\n");
        
        response.append("## Contest Information\n");
        response.append("**Contest ID:** ").append(contestId).append("\n");
        if (handle != null) {
            response.append("**Filtered by User:** ").append(handle).append("\n");
        }
        response.append("**Total Submissions:** ").append(submissions.size()).append("\n\n");
        
        response.append("## Recent Submissions\n\n");
        
        int displayCount = Math.min(submissions.size(), 15);
        for (int i = 0; i < displayCount; i++) {
            Submission submission = submissions.get(i);
            response.append("### ").append(i + 1).append(". Submission #").append(submission.getId()).append("\n");
            
            // Author
            if (submission.getAuthor() != null && submission.getAuthor().getMembers() != null && !submission.getAuthor().getMembers().isEmpty()) {
                response.append("- **Author:** ").append(submission.getAuthor().getMembers().get(0).getHandle()).append("\n");
            }
            
            // Problem
            if (submission.getProblem() != null) {
                response.append("- **Problem:** ").append(submission.getProblem().getIndex()).append(". ")
                        .append(submission.getProblem().getName()).append("\n");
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
            
            // Time and Memory
            if (submission.getTimeConsumedMillis() > 0) {
                response.append("- **Time:** ").append(submission.getTimeConsumedMillis()).append(" ms\n");
            }
            
            response.append("\n");
        }
        
        if (submissions.size() > displayCount) {
            response.append("*Showing ").append(displayCount).append(" out of ").append(submissions.size()).append(" submissions*\n");
        }
        
        response.append("---\n");
        response.append("🔗 **Contest URL:** https://codeforces.com/contest/").append(contestId);
        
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
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent("❌ Error: " + errorMessage)),
            true
        );
    }
}
