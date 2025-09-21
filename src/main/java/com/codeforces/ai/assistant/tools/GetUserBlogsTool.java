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
import ru.covariance.codeforcesapi.entities.BlogEntry;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class GetUserBlogsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetUserBlogsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetUserBlogsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_USER_BLOGS_TOOL_NAME,
                GET_USER_BLOGS_TOOL_DESCRIPTION,
                GET_USER_BLOGS_SCHEMA
        );

        logger.info("GetUserBlogsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_user_blogs request");
            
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
                logger.debug("Fetching blog entries for handle: {}", handle);
                
                List<BlogEntry> blogEntries = codeforcesService.getUserBlogs(handle);
                
                if (blogEntries.isEmpty()) {
                    return new CallToolResult(
                        List.of(new TextContent("📝 No blog entries found for user: " + handle)),
                        false
                    );
                }
                
                String response = buildUserBlogsResponse(blogEntries, handle);
                
                logger.info("Successfully retrieved {} blog entries for user: {}", blogEntries.size(), handle);
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch user blog entries: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildUserBlogsResponse(List<BlogEntry> blogEntries, String handle) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 📝 Blog Entries by ").append(handle).append("\n\n");
        
        response.append("## Blog Statistics\n");
        response.append("**Author:** ").append(handle).append("\n");
        response.append("**Total Blog Entries:** ").append(blogEntries.size()).append("\n\n");
        
        response.append("## 📚 Recent Blog Entries\n\n");
        
        int displayCount = Math.min(blogEntries.size(), 15);
        for (int i = 0; i < displayCount; i++) {
            BlogEntry entry = blogEntries.get(i);
            response.append("### ").append(i + 1).append(". ").append(entry.getTitle()).append("\n");
            
            // Author (should match handle, but let's be safe)
            if (entry.getAuthorHandle() != null) {
                response.append("- **Author:** ").append(entry.getAuthorHandle()).append("\n");
            }
            
            // Creation time
            if (entry.getCreationTimeSeconds() > 0) {
                String timeStr = formatTimestamp(entry.getCreationTimeSeconds());
                response.append("- **Created:** ").append(timeStr).append("\n");
            }
            
            // Modification time (if different from creation)
            if (entry.getModificationTimeSeconds() > 0 && 
                entry.getModificationTimeSeconds() != entry.getCreationTimeSeconds()) {
                String modTimeStr = formatTimestamp(entry.getModificationTimeSeconds());
                response.append("- **Modified:** ").append(modTimeStr).append("\n");
            }
            
            // Rating
            if (entry.getRating() != 0) {
                String ratingEmoji = entry.getRating() > 0 ? "👍" : "👎";
                response.append("- **Rating:** ").append(ratingEmoji).append(" ").append(entry.getRating()).append("\n");
            }
            
            // Tags
            if (entry.getTags() != null && !entry.getTags().isEmpty()) {
                response.append("- **Tags:** ").append(String.join(", ", entry.getTags())).append("\n");
            }
            
            // Blog URL
            response.append("- **URL:** https://codeforces.com/blog/entry/").append(entry.getId()).append("\n");
            
            response.append("\n");
        }
        
        if (blogEntries.size() > displayCount) {
            response.append("*Showing ").append(displayCount).append(" out of ").append(blogEntries.size()).append(" blog entries*\n");
        }
        
        response.append("---\n");
        response.append("👤 **Profile:** https://codeforces.com/profile/").append(handle);
        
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
