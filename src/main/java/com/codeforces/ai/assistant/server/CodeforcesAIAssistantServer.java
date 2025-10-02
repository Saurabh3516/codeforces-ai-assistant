package com.codeforces.ai.assistant.server;

import com.codeforces.ai.assistant.services.CodeforcesService;
import com.codeforces.ai.assistant.tools.*;

// Import all tool classes
import com.codeforces.ai.assistant.tools.GetUserDetailsTool;
import com.codeforces.ai.assistant.tools.GetUserSubmissionsTool;
import com.codeforces.ai.assistant.tools.SearchProblemsTool;
import com.codeforces.ai.assistant.tools.GetContestsTool;
import com.codeforces.ai.assistant.tools.GetUserRatingHistoryTool;
import com.codeforces.ai.assistant.tools.GetContestStandingsTool;
import com.codeforces.ai.assistant.tools.GetContestSubmissionsTool;
import com.codeforces.ai.assistant.tools.GetContestRatingChangesTool;
import com.codeforces.ai.assistant.tools.GetRatedUsersTool;
import com.codeforces.ai.assistant.tools.GetRecentSubmissionsTool;
import com.codeforces.ai.assistant.tools.GetRecentActionsTool;
import com.codeforces.ai.assistant.tools.GetUserBlogsTool;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema.Implementation;
import io.modelcontextprotocol.spec.McpSchema.ServerCapabilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.covariance.codeforcesapi.CodeforcesApi;

import static com.codeforces.ai.assistant.constants.Constants.*;

/**
 * Main MCP Server for Codeforces AI Assistant
 * <p>
 * This server provides AI assistants with tools to interact with Codeforces platform,
 * including user analysis, problem recommendations, and competitive programming insights.
 */
public class CodeforcesAIAssistantServer {

    private static final Logger logger = LoggerFactory.getLogger(CodeforcesAIAssistantServer.class);

    private final CodeforcesService codeforcesService;

    // All MCP Tools
    private final GetUserDetailsTool getUserDetailsTool;
    private final SearchProblemsTool searchProblemsTool;
    private final GetUserSubmissionsTool getUserSubmissionsTool;
    private final GetContestsTool getContestsTool;
    private final GetUserRatingHistoryTool getUserRatingHistoryTool;
    private final GetContestStandingsTool getContestStandingsTool;
    private final GetContestSubmissionsTool getContestSubmissionsTool;
    private final GetContestRatingChangesTool getContestRatingChangesTool;
    private final GetRatedUsersTool getRatedUsersTool;
    private final GetRecentSubmissionsTool getRecentSubmissionsTool;
    private final GetRecentActionsTool getRecentActionsTool;
    private final GetUserBlogsTool getUserBlogsTool;

    public CodeforcesAIAssistantServer() {
        // Initialize Codeforces API (no authentication for public endpoints)
        CodeforcesApi codeforcesApi = new CodeforcesApi(null, null, EN);

        // Initialize services
        this.codeforcesService = new CodeforcesService(codeforcesApi);

        // Initialize all tools
        this.getUserDetailsTool = new GetUserDetailsTool(codeforcesService);
        this.searchProblemsTool = new SearchProblemsTool(codeforcesService);
        this.getUserSubmissionsTool = new GetUserSubmissionsTool(codeforcesService);
        this.getContestsTool = new GetContestsTool(codeforcesService);
        this.getUserRatingHistoryTool = new GetUserRatingHistoryTool(codeforcesService);
        this.getContestStandingsTool = new GetContestStandingsTool(codeforcesService);
        this.getContestSubmissionsTool = new GetContestSubmissionsTool(codeforcesService);
        this.getContestRatingChangesTool = new GetContestRatingChangesTool(codeforcesService);
        this.getRatedUsersTool = new GetRatedUsersTool(codeforcesService);
        this.getRecentSubmissionsTool = new GetRecentSubmissionsTool(codeforcesService);
        this.getRecentActionsTool = new GetRecentActionsTool(codeforcesService);
        this.getUserBlogsTool = new GetUserBlogsTool(codeforcesService);

        logger.info("Codeforces AI Assistant Server initialized");
    }

    /**
     * Starts the MCP server with stdio transport
     */
    public void start() {
        logger.info("Starting Codeforces AI Assistant MCP Server...");

        try {
            // Create stdio transport provider
            StdioServerTransportProvider transportProvider = new StdioServerTransportProvider();

            // Configure server capabilities
            ServerCapabilities capabilities = ServerCapabilities.builder()
                    .tools(true)  // We provide tools
                    .logging()    // We support logging
                    .build();

            // Create server info
            Implementation serverInfo = new Implementation(
                    CODEFORCES_AI_ASSISTANT_SERVER_NAME,
                    CODEFORCES_AI_ASSISTANT_SERVER_VERSION
            );

            logger.info("Building MCP Server with transport provider...");

            // Build and start the MCP server
            var mcpServer = McpServer.async(transportProvider)
                    .serverInfo(serverInfo)
                    .capabilities(capabilities)
                    .toolCall(
                            getUserDetailsTool.getTool(),
                            getUserDetailsTool::handle
                    )
                    .toolCall(
                            searchProblemsTool.getTool(),
                            searchProblemsTool::handle
                    )
                    .toolCall(
                            getUserSubmissionsTool.getTool(),
                            getUserSubmissionsTool::handle
                    )
                    .toolCall(
                            getContestsTool.getTool(),
                            getContestsTool::handle
                    )
                    .toolCall(
                            getUserRatingHistoryTool.getTool(),
                            getUserRatingHistoryTool::handle
                    )
                    .toolCall(
                            getContestStandingsTool.getTool(),
                            getContestStandingsTool::handle
                    )
                    .toolCall(
                            getContestSubmissionsTool.getTool(),
                            getContestSubmissionsTool::handle
                    )
                    .toolCall(
                            getContestRatingChangesTool.getTool(),
                            getContestRatingChangesTool::handle
                    )
                    .toolCall(
                            getRatedUsersTool.getTool(),
                            getRatedUsersTool::handle
                    )
                    .toolCall(
                            getRecentSubmissionsTool.getTool(),
                            getRecentSubmissionsTool::handle
                    )
                    .toolCall(
                            getRecentActionsTool.getTool(),
                            getRecentActionsTool::handle
                    )
                    .toolCall(
                            getUserBlogsTool.getTool(),
                            getUserBlogsTool::handle
                    )
                    .build();

            logger.info("MCP Server built successfully!");
            logger.info("Available tools (12 total):");
            logger.info("- get_user_details: Get comprehensive user information from Codeforces");
            logger.info("- search_problems: Search for problems by tags and difficulty rating");
            logger.info("- get_user_submissions: Get user submissions with pagination support");
            logger.info("- get_contests: Get list of contests (regular or gym)");
            logger.info("- get_user_rating_history: Get user's rating progression over time");
            logger.info("- get_contest_standings: Get contest leaderboard/standings");
            logger.info("- get_contest_submissions: Get submissions for specific contest");
            logger.info("- get_contest_rating_changes: Get rating changes after contest");
            logger.info("- get_rated_users: Get list of all rated users");
            logger.info("- get_recent_submissions: Get recent submissions across platform");
            logger.info("- get_recent_actions: Get recent platform activities");
            logger.info("- get_user_blogs: Get blog entries by specific user");
            logger.info("Server is running on stdio transport - ready for MCP client connections");
            logger.info("Waiting for JSON-RPC messages on stdin...");

            // Start HTTP health server for Railway/deployment platform compatibility
            HttpHealthServer httpServer = null;
            try {
                // Use PORT environment variable if available (Railway), otherwise default to 8080
                int httpPort = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
                httpServer = new HttpHealthServer(httpPort, codeforcesService);
                httpServer.start();
                logger.info("HTTP health server started on port {} for platform compatibility", httpPort);
            } catch (Exception e) {
                logger.warn("Failed to start HTTP health server: {}", e.getMessage());
                logger.info("Continuing with stdio-only mode...");
            }

            // Setup shutdown hook
            final HttpHealthServer finalHttpServer = httpServer;
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Shutting down Codeforces AI Assistant...");
                try {
                    mcpServer.close();
                    if (finalHttpServer != null) {
                        finalHttpServer.stop();
                    }
                } catch (Exception e) {
                    logger.error("Error during shutdown: {}", e.getMessage());
                }
            }));

            // Important: For stdio servers, we need to keep the main thread alive
            // The transport provider runs in background threads and handles stdin/stdout
            logger.info("Server is now running and processing messages...");

            // Keep the main thread alive while background threads handle MCP messages
            try {
                Object lock = new Object();
                synchronized (lock) {
                    lock.wait(); // Block forever to keep server alive
                }
            } catch (InterruptedException e) {
                logger.info("Server interrupted, shutting down gracefully...");
                Thread.currentThread().interrupt();
            }

        } catch (Exception e) {
            logger.error("Failed to start MCP server: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to start MCP server", e);
        }
    }
}
