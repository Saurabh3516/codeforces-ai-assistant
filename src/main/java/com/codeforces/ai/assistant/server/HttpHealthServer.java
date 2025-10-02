package com.codeforces.ai.assistant.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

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

    public HttpHealthServer(int port) {
        this.port = port;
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
        
        // Use a background thread pool
        server.setExecutor(Executors.newFixedThreadPool(2));
        server.start();
        
        logger.info("HTTP Health Server started on port {}", port);
        logger.info("Health check available at: http://localhost:{}/health", port);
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
                    "    \"/health\": \"Health check endpoint\"\n" +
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
}
