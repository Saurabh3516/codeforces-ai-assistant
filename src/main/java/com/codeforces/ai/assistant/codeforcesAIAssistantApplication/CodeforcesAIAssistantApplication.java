package com.codeforces.ai.assistant.codeforcesAIAssistantApplication;

import com.codeforces.ai.assistant.server.CodeforcesAIAssistantServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.codeforces.ai.assistant.constants.Constants.RU_COVARIANCE_CODEFORCES_API_CLASS;

public class CodeforcesAIAssistantApplication {
    private static final Logger logger = LoggerFactory.getLogger(CodeforcesAIAssistantApplication.class);

    public void run(String[] args) {
        try {
            logger.info("Starting Codeforces AI Assistant MCP Server...");
            validateDependencies();
            startServer();
        } catch (Exception e) {
            handleStartupFailure(e);
        }
    }

    private void validateDependencies() throws Exception {
        Class.forName(RU_COVARIANCE_CODEFORCES_API_CLASS);
        logger.info("Codeforces API loaded successfully");
    }

    private void startServer() {
        // Initialize and start the MCP server
        CodeforcesAIAssistantServer server = new CodeforcesAIAssistantServer();
        server.start();
    }

    private void handleStartupFailure(Exception exception) {
        if (exception instanceof ClassNotFoundException) {
            logger.error("Failed to load Codeforces API: {}", exception.getMessage());
        } else {
            logger.error("Failed to start application: {}", exception.getMessage(), exception);
        }
        System.exit(1);
    }
}
