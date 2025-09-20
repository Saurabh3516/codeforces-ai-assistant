package com.codeforces.ai.assistant.tools;

import com.codeforces.ai.assistant.services.CodeforcesService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.modelcontextprotocol.server.McpAsyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.Tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.Problem;


import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class SearchProblemsTool {
    private static final Logger logger = LoggerFactory.getLogger(SearchProblemsTool.class);
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public SearchProblemsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                SEARCH_PROBLEMS_TOOL_NAME,
                SEARCH_PROBLEMS_TOOL_DESCRIPTION,
                SEARCH_PROBLEMS_SCHEMA
        );

        logger.info("SearchProblemsTool initialized");
    }

    public Tool getTool() {
        return tool;
    }

    /**
     * Handle the tool call to search problems
     */
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing search_problems request");

            try {
                // Parse and validate input
                Map<String, Object> arguments = objectMapper.convertValue(
                        request.arguments(),
                        new TypeReference<Map<String, Object>>() {}
                );

                // Extract parameters with defaults
                @SuppressWarnings("unchecked")
                List<String> tags = (List<String>) arguments.get(TAGS);
                Integer minRating = (Integer) arguments.get(MIN_RATING);
                Integer maxRating = (Integer) arguments.get(MAX_RATING);
                Integer limitObj = (Integer) arguments.get(LIMIT);
                int limit = limitObj != null ? limitObj : 20; // Default limit

                logger.debug("Searching problems with tags: {}, minRating: {}, maxRating: {}, limit: {}",
                        tags, minRating, maxRating, limit);

                // Call service to get problems
                List<Problem> problems = codeforcesService.getProblemSet(tags, minRating, maxRating, limit);

                if (problems.isEmpty()) {
                    return new CallToolResult(
                            List.of(new TextContent("No problems found matching your criteria. Try adjusting the tags or rating range.")),
                            false
                    );
                }

                // Build comprehensive response
                String problemsResponse = buildProblemsResponse(problems, tags, minRating, maxRating);

                logger.info("Successfully found {} problems matching criteria", problems.size());

                return new CallToolResult(
                        List.of(new TextContent(problemsResponse)),
                        false
                );

            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to search problems: " + e.getMessage());

            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }

    /**
     * Build a comprehensive, formatted response with problem details
     */
    private String buildProblemsResponse(List<Problem> problems, List<String> tags, Integer minRating, Integer maxRating) {
        StringBuilder response = new StringBuilder();

        // Header with search criteria
        response.append("# Codeforces Problems Search Results\n\n");

        // Search criteria summary
        response.append("## Search Criteria\n");
        if (tags != null && !tags.isEmpty()) {
            response.append("**Tags:** ").append(String.join(", ", tags)).append("\n");
        }
        if (minRating != null) {
            response.append("**Min Rating:** ").append(minRating).append("\n");
        }
        if (maxRating != null) {
            response.append("**Max Rating:** ").append(maxRating).append("\n");
        }
        response.append("**Results:** ").append(problems.size()).append(" problems (randomized)\n\n");

        // Problems list
        response.append("## Problems\n\n");

        for (int i = 0; i < problems.size(); i++) {
            Problem problem = problems.get(i);
            response.append("### ").append(i + 1).append(". ").append(problem.getName()).append("\n");

            // Problem details
            response.append("- **Contest:** ").append(problem.getContestId()).append(problem.getIndex()).append("\n");

            if (problem.getRating() > 0) {
                response.append("- **Rating:** ").append(problem.getRating()).append(" \n");
            } else {
                response.append("- **Rating:** Unrated\n");
            }

            if (problem.getTags() != null && !problem.getTags().isEmpty()) {
                response.append("- **Tags:** ").append(String.join(", ", problem.getTags())).append("\n");
            }

            // Problem URL
            response.append("- **URL:** https://codeforces.com/contest/")
                    .append(problem.getContestId())
                    .append("/problem/")
                    .append(problem.getIndex())
                    .append("\n\n");
        }

        response.append("---\n");
        response.append(" **Tip:** Results are randomized each time to help you discover different problems!\n");
        response.append(" **Run again** to get a different set of problems with the same criteria.");

        return response.toString();
    }

    /**
     * Create an error result for tool responses
     */
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
                List.of(new TextContent(" Error: " + errorMessage)),
                true
        );
    }
}
