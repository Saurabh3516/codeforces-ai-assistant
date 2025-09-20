package com.codeforces.ai.assistant.utils;

import com.codeforces.ai.assistant.constants.ToolsConstants;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

public class CommonUtils {
    private static final Logger logger = LoggerFactory.getLogger(CommonUtils.class);

    /**
     * Load JSON schema from resources as JsonNode
     */
    public static JsonNode loadSchemaJsonFromFile(String resourcePath) {
        try (InputStream inputStream = ToolsConstants.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new RuntimeException("Schema file not found: " + resourcePath);
            }
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readTree(inputStream);

        } catch (IOException e) {
            logger.error("Failed to load schema from {}: {}", resourcePath, e.getMessage());
            throw new RuntimeException("Failed to load schema: " + resourcePath, e);
        }
    }
}
