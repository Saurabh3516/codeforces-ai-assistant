package com.codeforces.ai.assistant.constants;

public class ToolsConstants {
    public static final String GET_USER_DETAILS_TOOL_NAME = "get_user_details";
    public static final String GET_USER_DETAILS_SCHEMA = "{ \"type\": \"object\", \"properties\": {\"handle\": {\"type\": \"string\",\"description\": \"Codeforces username/handle to get details for\",\"minLength\": 1,\"maxLength\": 24}},\"required\": [\"handle\"],\"additionalProperties\": false }";
}
