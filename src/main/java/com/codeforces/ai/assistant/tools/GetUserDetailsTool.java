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
import java.util.Optional;

/**
 * MCP Tool for getting comprehensive Codeforces user details
 * 
 * This tool allows AI assistants to fetch detailed information about
 * Codeforces users including ratings, achievements, and profile data.
 */
public class GetUserDetailsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetUserDetailsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    // Tool definition
    private final Tool tool;
    
    public GetUserDetailsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();
        
        // Define the tool schema
        String inputSchema = "{ \"type\": \"object\", \"properties\": {\"handle\": {\"type\": \"string\",\"description\": \"Codeforces username/handle to get details for\",\"minLength\": 1,\"maxLength\": 24}},\"required\": [\"handle\"],\"additionalProperties\": false }";
        
        this.tool = new Tool(
            "get_user_details",
            "Retrieve comprehensive information about a Codeforces user including rating, country, organization, achievements, and profile details.",
            inputSchema
        );
        
        logger.info("✅ GetUserDetailsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    /**
     * Handle the tool call to get user details
     */
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("🔍 Processing get_user_details request");
            
            try {
                // Parse and validate input
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                String handle = (String) arguments.get("handle");
                if (handle == null || handle.trim().isEmpty()) {
                    return createErrorResult("Handle is required and cannot be empty");
                }
                
                handle = handle.trim();
                logger.debug("Looking up user details for handle: {}", handle);
                
                // Fetch user information
                Optional<User> userOpt = codeforcesService.getUserInfo(handle);
                
                if (userOpt.isEmpty()) {
                    return createErrorResult("User not found with handle: " + handle);
                }
                
                User user = userOpt.get();
                
                // Build comprehensive user details response
                String userDetails = buildUserDetailsResponse(user);
                
                logger.info("✅ Successfully retrieved user details for: {}", handle);
                
                return new CallToolResult(
                    List.of(new TextContent(userDetails)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("❌ Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch user data: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("❌ Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    /**
     * Build a comprehensive, human-readable response with user details
     */
    private String buildUserDetailsResponse(User user) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 🏆 Codeforces User Profile\n\n");
        
        // Basic Information
        response.append("## 📋 Basic Information\n");
        response.append("**Handle:** ").append(user.getHandle()).append("\n");
        
        if (user.getFirstName() != null && !user.getFirstName().isEmpty()) {
            response.append("**First Name:** ").append(user.getFirstName()).append("\n");
        }
        
        if (user.getLastName() != null && !user.getLastName().isEmpty()) {
            response.append("**Last Name:** ").append(user.getLastName()).append("\n");
        }
        
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            response.append("**Email:** ").append(user.getEmail()).append("\n");
        }
        
        // Profile & Avatar
        response.append("\n## 🖼️ Profile\n");
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            response.append("**Profile Picture:** ").append(user.getAvatar()).append("\n");
        }
        
        if (user.getTitlePhoto() != null && !user.getTitlePhoto().isEmpty()) {
            response.append("**Title Photo:** ").append(user.getTitlePhoto()).append("\n");
        }
        
        // Location & Organization
        if (user.getCountry() != null || user.getCity() != null || user.getOrganization() != null) {
            response.append("\n## 🌍 Location & Organization\n");
            
            if (user.getCountry() != null && !user.getCountry().isEmpty()) {
                response.append("**Country:** ").append(user.getCountry()).append("\n");
            }
            
            if (user.getCity() != null && !user.getCity().isEmpty()) {
                response.append("**City:** ").append(user.getCity()).append("\n");
            }
            
            if (user.getOrganization() != null && !user.getOrganization().isEmpty()) {
                response.append("**Organization:** ").append(user.getOrganization()).append("\n");
            }
        }
        
        // Competitive Programming Stats
        response.append("\n## 🏅 Competitive Programming Stats\n");
        
        if (user.getRating() != 0) {
            response.append("**Current Rating:** ").append(user.getRating()).append("\n");
        }
        
        if (user.getMaxRating() != 0) {
            response.append("**Max Rating:** ").append(user.getMaxRating()).append("\n");
        }
        
        if (user.getRank() != null && !user.getRank().isEmpty()) {
            response.append("**Current Rank:** ").append(user.getRank()).append("\n");
        }
        
        if (user.getMaxRank() != null && !user.getMaxRank().isEmpty()) {
            response.append("**Max Rank:** ").append(user.getMaxRank()).append("\n");
        }
        
        // Registration & Activity
        if (user.getRegistrationTimeSeconds() != 0) {
            response.append("\n## 📅 Account Information\n");
            response.append("**Registration Date:** ").append(
                java.time.Instant.ofEpochSecond(user.getRegistrationTimeSeconds())
                    .toString().substring(0, 10)
            ).append("\n");
        }
        
        if (user.getLastOnlineTimeSeconds() != 0) {
            response.append("**Last Online:** ").append(
                java.time.Instant.ofEpochSecond(user.getLastOnlineTimeSeconds())
                    .toString().substring(0, 10)
            ).append("\n");
        }
        
        // Contribution & Friends
        response.append("\n## 🤝 Community\n");
        response.append("**Contribution:** ").append(user.getContribution()).append("\n");
        
        if (user.getFriendOfCount() > 0) {
            response.append("**Friend of Count:** ").append(user.getFriendOfCount()).append(" users\n");
        }
        
        response.append("\n---\n");
        response.append("*Data retrieved from Codeforces API*");
        
        return response.toString();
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