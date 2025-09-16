package com.codeforces.ai.assistant;

import com.codeforces.ai.assistant.server.CodeforcesAIAssistantServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for the Codeforces AI Assistant MCP Server
 * 
 * This application provides an MCP (Model Context Protocol) server that enables
 * AI assistants to interact with the Codeforces competitive programming platform.
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("🚀 Starting Codeforces AI Assistant MCP Server...");
        
        try {
            // Test Codeforces API availability
            Class.forName("ru.covariance.codeforcesapi.CodeforcesApi");
            logger.info("✅ Codeforces API loaded successfully");
            
            // Initialize and start the MCP server
            CodeforcesAIAssistantServer server = new CodeforcesAIAssistantServer();
            server.start();
            
        } catch (ClassNotFoundException e) {
            logger.error("❌ Failed to load Codeforces API: {}", e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            logger.error("❌ Failed to start application: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}
