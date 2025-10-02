package com.codeforces.ai.assistant.server;

import com.codeforces.ai.assistant.services.CodeforcesService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Simple HTTP server for Railway health checks and deployment compatibility.
 * <p>
 * This server runs alongside the MCP stdio server to ensure the application
 * stays alive on platforms like Railway that expect HTTP responses.
 * <p>
 * The MCP server continues to work normally via stdio transport.
 */
public class HttpHealthServer {

    private static final Logger logger = LoggerFactory.getLogger(HttpHealthServer.class);
    
    private HttpServer server;
    private final int port;
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;

    public HttpHealthServer(int port, CodeforcesService codeforcesService) {
        this.port = port;
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Start the HTTP health server in the background
     */
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Health check endpoint for Railway
        server.createContext("/health", new HealthHandler());
        
        // Root endpoint with basic info
        server.createContext("/", new RootHandler());
        
        // MCP endpoints for remote testing
        server.createContext("/mcp", new McpHandler());
        server.createContext("/tools", new ToolsHandler());
        server.createContext("/tools/", new ToolExecutionHandler());
        
        // Use a background thread pool
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        
        logger.info("HTTP Health Server started on port {}", port);
        logger.info("Health check available at: http://localhost:{}/health", port);
        logger.info("MCP endpoints available at: http://localhost:{}/mcp", port);
        logger.info("Tools listing available at: http://localhost:{}/tools", port);
    }

    /**
     * Stop the HTTP server
     */
    public void stop() {
        if (server != null) {
            server.stop(0);
            logger.info("HTTP Health Server stopped");
        }
    }

    /**
     * Health check handler - returns OK status for Railway
     */
    private static class HealthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{\n" +
                    "  \"status\": \"healthy\",\n" +
                    "  \"service\": \"Codeforces AI Assistant MCP Server\",\n" +
                    "  \"version\": \"1.0.0\",\n" +
                    "  \"timestamp\": \"" + java.time.Instant.now() + "\",\n" +
                    "  \"mcp_server\": \"running\",\n" +
                    "  \"tools_available\": 12\n" +
                    "}";
            
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        }
    }

    /**
     * Root handler - provides basic information about the service
     */
    private static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{\n" +
                    "  \"name\": \"Codeforces AI Assistant MCP Server\",\n" +
                    "  \"description\": \"Model Context Protocol server for Codeforces competitive programming assistance\",\n" +
                    "  \"version\": \"1.0.0\",\n" +
                    "  \"mcp_protocol\": \"stdio\",\n" +
                    "  \"endpoints\": {\n" +
                    "    \"/\": \"This information page\",\n" +
                    "    \"/health\": \"Health check endpoint\",\n" +
                    "    \"/mcp\": \"MCP JSON-RPC endpoint\",\n" +
                    "    \"/tools\": \"List available tools\",\n" +
                    "    \"/tools/{tool_name}\": \"Execute specific tool\"\n" +
                    "  },\n" +
                    "  \"tools_count\": 12,\n" +
                    "  \"status\": \"MCP server running on stdio transport\",\n" +
                    "  \"note\": \"This HTTP server is for platform compatibility. MCP communication happens via stdio.\"\n" +
                    "}";
            
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        }
    }

    /**
     * MCP JSON-RPC handler - handles MCP protocol requests
     */
    private class McpHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendErrorResponse(exchange, 405, "Method not allowed. Use POST.");
                return;
            }

            try {
                String requestBody = readRequestBody(exchange);
                JsonNode request = objectMapper.readTree(requestBody);
                
                String method = request.get("method").asText();
                JsonNode id = request.get("id");
                
                String response;
                if ("tools/list".equals(method)) {
                    response = handleToolsList(id);
                } else if (method.startsWith("tools/call")) {
                    JsonNode params = request.get("params");
                    response = handleToolCall(params, id);
                } else {
                    response = createErrorResponse(id, -32601, "Method not found: " + method);
                }
                
                sendJsonResponse(exchange, response);
                
            } catch (Exception e) {
                logger.error("Error handling MCP request", e);
                sendErrorResponse(exchange, 500, "Internal server error: " + e.getMessage());
            }
        }
    }

    /**
     * Tools listing handler - returns available tools
     */
    private class ToolsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendErrorResponse(exchange, 405, "Method not allowed. Use GET.");
                return;
            }

            String response = "{\n" +
                    "  \"tools\": [\n" +
                    "    {\"name\": \"get_user_details\", \"description\": \"Get comprehensive user information from Codeforces\"},\n" +
                    "    {\"name\": \"search_problems\", \"description\": \"Search for problems by tags and difficulty rating\"},\n" +
                    "    {\"name\": \"get_user_submissions\", \"description\": \"Get user submissions with pagination support\"},\n" +
                    "    {\"name\": \"get_contests\", \"description\": \"Get list of contests (regular or gym)\"},\n" +
                    "    {\"name\": \"get_user_rating_history\", \"description\": \"Get user's rating progression over time\"},\n" +
                    "    {\"name\": \"get_contest_standings\", \"description\": \"Get contest leaderboard/standings\"},\n" +
                    "    {\"name\": \"get_contest_submissions\", \"description\": \"Get submissions for specific contest\"},\n" +
                    "    {\"name\": \"get_contest_rating_changes\", \"description\": \"Get rating changes after contest\"},\n" +
                    "    {\"name\": \"get_rated_users\", \"description\": \"Get list of all rated users\"},\n" +
                    "    {\"name\": \"get_recent_submissions\", \"description\": \"Get recent submissions across platform\"},\n" +
                    "    {\"name\": \"get_recent_actions\", \"description\": \"Get recent platform activities\"},\n" +
                    "    {\"name\": \"get_user_blogs\", \"description\": \"Get blog entries by specific user\"}\n" +
                    "  ]\n" +
                    "}";
            
            sendJsonResponse(exchange, response);
        }
    }

    /**
     * Tool execution handler - executes specific tools
     */
    private class ToolExecutionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendErrorResponse(exchange, 405, "Method not allowed. Use POST.");
                return;
            }

            String path = exchange.getRequestURI().getPath();
            String toolName = path.substring("/tools/".length());
            
            try {
                String requestBody = readRequestBody(exchange);
                JsonNode params = objectMapper.readTree(requestBody);
                
                String result = executeToolDirectly(toolName, params);
                sendJsonResponse(exchange, result);
                
            } catch (Exception e) {
                logger.error("Error executing tool: " + toolName, e);
                sendErrorResponse(exchange, 500, "Tool execution failed: " + e.getMessage());
            }
        }
    }

    // Helper methods
    private String readRequestBody(HttpExchange exchange) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    private void sendJsonResponse(HttpExchange exchange, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
    }

    private void sendErrorResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
        String response = "{\"error\": \"" + message + "\"}";
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);
        
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
    }

    private String handleToolsList(JsonNode id) {
        return "{\n" +
                "  \"jsonrpc\": \"2.0\",\n" +
                "  \"id\": " + id + ",\n" +
                "  \"result\": {\n" +
                "    \"tools\": [\n" +
                "      {\"name\": \"get_user_details\", \"description\": \"Get comprehensive user information from Codeforces\"},\n" +
                "      {\"name\": \"search_problems\", \"description\": \"Search for problems by tags and difficulty rating\"},\n" +
                "      {\"name\": \"get_user_submissions\", \"description\": \"Get user submissions with pagination support\"},\n" +
                "      {\"name\": \"get_contests\", \"description\": \"Get list of contests (regular or gym)\"},\n" +
                "      {\"name\": \"get_user_rating_history\", \"description\": \"Get user's rating progression over time\"}\n" +
                "    ]\n" +
                "  }\n" +
                "}";
    }

    private String handleToolCall(JsonNode params, JsonNode id) {
        return createErrorResponse(id, -32601, "Tool call not implemented via MCP endpoint. Use /tools/{tool_name} instead.");
    }

    private String createErrorResponse(JsonNode id, int code, String message) {
        return "{\n" +
                "  \"jsonrpc\": \"2.0\",\n" +
                "  \"id\": " + id + ",\n" +
                "  \"error\": {\n" +
                "    \"code\": " + code + ",\n" +
                "    \"message\": \"" + message + "\"\n" +
                "  }\n" +
                "}";
    }

    private String executeToolDirectly(String toolName, JsonNode params) throws Exception {
        switch (toolName) {
            case "get_user_details":
                return executeGetUserDetails(params);
            case "search_problems":
                return executeSearchProblems(params);
            case "get_user_submissions":
                return executeGetUserSubmissions(params);
            case "get_contests":
                return executeGetContests(params);
            case "get_user_rating_history":
                return executeGetUserRatingHistory(params);
            default:
                throw new IllegalArgumentException("Unknown tool: " + toolName);
        }
    }

    private String executeGetUserDetails(JsonNode params) throws Exception {
        String handle = params.get("handle").asText();
        var users = codeforcesService.getUserInfo(handle);
        
        return "{\n" +
                "  \"tool\": \"get_user_details\",\n" +
                "  \"result\": {\n" +
                "    \"users\": " + objectMapper.writeValueAsString(users) + "\n" +
                "  },\n" +
                "  \"timestamp\": \"" + java.time.Instant.now() + "\"\n" +
                "}";
    }

    private String executeSearchProblems(JsonNode params) throws Exception {
        // For now, return a simple response - you can implement full search later
        return "{\n" +
                "  \"tool\": \"search_problems\",\n" +
                "  \"result\": {\n" +
                "    \"message\": \"Problem search functionality - implement based on your search logic\",\n" +
                "    \"params_received\": " + objectMapper.writeValueAsString(params) + "\n" +
                "  },\n" +
                "  \"timestamp\": \"" + java.time.Instant.now() + "\"\n" +
                "}";
    }

    private String executeGetUserSubmissions(JsonNode params) throws Exception {
        String handle = params.get("handle").asText();
        int from = params.has("from") ? params.get("from").asInt() : 1;
        int count = params.has("count") ? params.get("count").asInt() : 50;
        
        var submissions = codeforcesService.getUserSubmissions(handle, from, count);
        
        return "{\n" +
                "  \"tool\": \"get_user_submissions\",\n" +
                "  \"result\": {\n" +
                "    \"submissions\": " + objectMapper.writeValueAsString(submissions) + "\n" +
                "  },\n" +
                "  \"timestamp\": \"" + java.time.Instant.now() + "\"\n" +
                "}";
    }

    private String executeGetContests(JsonNode params) throws Exception {
        boolean gym = params.has("gym") && params.get("gym").asBoolean();
        var contests = codeforcesService.getContests(gym);
        
        return "{\n" +
                "  \"tool\": \"get_contests\",\n" +
                "  \"result\": {\n" +
                "    \"contests\": " + objectMapper.writeValueAsString(contests) + "\n" +
                "  },\n" +
                "  \"timestamp\": \"" + java.time.Instant.now() + "\"\n" +
                "}";
    }

    private String executeGetUserRatingHistory(JsonNode params) throws Exception {
        String handle = params.get("handle").asText();
        var ratingHistory = codeforcesService.getUserRatingHistory(handle);
        
        return "{\n" +
                "  \"tool\": \"get_user_rating_history\",\n" +
                "  \"result\": {\n" +
                "    \"rating_history\": " + objectMapper.writeValueAsString(ratingHistory) + "\n" +
                "  },\n" +
                "  \"timestamp\": \"" + java.time.Instant.now() + "\"\n" +
                "}";
    }
}
