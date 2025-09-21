package com.codeforces.ai.assistant.constants;

import com.codeforces.ai.assistant.utils.CommonUtils;

public class ToolsConstants {
    // Get User Details Tool Constants
    public static final String GET_USER_DETAILS_TOOL_NAME = "get_user_details";
    public static final String GET_USER_DETAILS_TOOL_DESCRIPTION = "Retrieve comprehensive information about a Codeforces user including rating, country, organization, achievements, and profile details.";
    public static final String GET_USER_DETAILS_SCHEMA_FILE_PATH = "/schema/user_details_request_schema.json";
    public static final String GET_USER_DETAILS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_USER_DETAILS_SCHEMA_FILE_PATH).toString();
    
    // Search Problems Tool Constants
    public static final String SEARCH_PROBLEMS_TOOL_NAME = "search_problems";
    public static final String SEARCH_PROBLEMS_TOOL_DESCRIPTION = "Search for Codeforces problems by tags and difficulty rating with randomized results to avoid repetition";
    public static final String SEARCH_PROBLEMS_SCHEMA_FILE_PATH = "/schema/search_problems_request_schema.json";
    public static final String SEARCH_PROBLEMS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(SEARCH_PROBLEMS_SCHEMA_FILE_PATH).toString();

    // Get User Submissions Tool Constants
    public static final String GET_USER_SUBMISSIONS_TOOL_NAME = "get_user_submissions";
    public static final String GET_USER_SUBMISSIONS_TOOL_DESCRIPTION = "Retrieve submissions of a specified Codeforces user with pagination support";
    public static final String GET_USER_SUBMISSIONS_SCHEMA_FILE_PATH = "/schema/user_submissions_request_schema.json";
    public static final String GET_USER_SUBMISSIONS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_USER_SUBMISSIONS_SCHEMA_FILE_PATH).toString();

    // Parameter names for get_user_details tool
    public static final String HANDLE = "handle";
    
    // Parameter names for search_problems tool
    public static final String TAGS = "tags";
    public static final String MIN_RATING = "min_rating";
    public static final String MAX_RATING = "max_rating";
    public static final String LIMIT = "limit";
    
    // Parameter names for get_user_submissions tool
    public static final String FROM = "from";
    public static final String COUNT = "count";
}
