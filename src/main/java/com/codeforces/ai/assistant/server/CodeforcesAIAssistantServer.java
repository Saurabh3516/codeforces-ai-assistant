package com.codeforces.ai.assistant.server;

import com.codeforces.ai.assistant.services.CodeforcesService;
import com.codeforces.ai.assistant.tools.GetUserDetailsTool;
import com.codeforces.ai.assistant.tools.GetUserSubmissionsTool;
import com.codeforces.ai.assistant.tools.SearchProblemsTool;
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
 * 
 * This server provides AI assistants with tools to interact with Codeforces platform,
 * including user analysis, problem recommendations, and competitive programming insights.
 */
public class CodeforcesAIAssistantServer {
    
    private static final Logger logger = LoggerFactory.getLogger(CodeforcesAIAssistantServer.class);
    
    private final CodeforcesService codeforcesService;
    private final GetUserDetailsTool getUserDetailsTool;
    private final SearchProblemsTool searchProblemsTool;
    private final GetUserSubmissionsTool getUserSubmissionsTool;

    public CodeforcesAIAssistantServer() {
        // Initialize Codeforces API (no authentication for public endpoints)
        CodeforcesApi codeforcesApi = new CodeforcesApi(null, null, EN);

        // Initialize services
        this.codeforcesService = new CodeforcesService(codeforcesApi);

        // Initialize tools
        this.getUserDetailsTool = new GetUserDetailsTool(codeforcesService);
        this.searchProblemsTool = new SearchProblemsTool(codeforcesService);
        this.getUserSubmissionsTool = new GetUserSubmissionsTool(codeforcesService);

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
                    .build();

            logger.info("MCP Server built successfully!");
            logger.info("Available tools:");
            logger.info("- get_user_details: Get comprehensive user information from Codeforces");
            logger.info("- search_problems: Search for problems by tags and difficulty rating");
            logger.info("Server is running on stdio transport - ready for MCP client connections");
            logger.info("Waiting for JSON-RPC messages on stdin...");

            // Setup shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("Shutting down Codeforces AI Assistant...");
                try {
                    mcpServer.close();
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
