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
    
    // Get Contests Tool Constants
    public static final String GET_CONTESTS_TOOL_NAME = "get_contests";
    public static final String GET_CONTESTS_TOOL_DESCRIPTION = "Retrieve list of Codeforces contests (regular or gym contests)";
    public static final String GET_CONTESTS_SCHEMA_FILE_PATH = "/schema/get_contests_request_schema.json";
    public static final String GET_CONTESTS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_CONTESTS_SCHEMA_FILE_PATH).toString();

    // Parameter names for get_user_submissions tool
    public static final String FROM = "from";
    public static final String COUNT = "count";
    
    // Get Contest Standings Tool Constants
    public static final String GET_CONTEST_STANDINGS_TOOL_NAME = "get_contest_standings";
    public static final String GET_CONTEST_STANDINGS_TOOL_DESCRIPTION = "Get contest standings/leaderboard with participant rankings";
    public static final String GET_CONTEST_STANDINGS_SCHEMA_FILE_PATH = "/schema/get_contest_standings_request_schema.json";
    public static final String GET_CONTEST_STANDINGS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_CONTEST_STANDINGS_SCHEMA_FILE_PATH).toString();

    // Get Contest Submissions Tool Constants
    public static final String GET_CONTEST_SUBMISSIONS_TOOL_NAME = "get_contest_submissions";
    public static final String GET_CONTEST_SUBMISSIONS_TOOL_DESCRIPTION = "Get submissions for a specific contest with filtering options";
    public static final String GET_CONTEST_SUBMISSIONS_SCHEMA_FILE_PATH = "/schema/get_contest_submissions_request_schema.json";
    public static final String GET_CONTEST_SUBMISSIONS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_CONTEST_SUBMISSIONS_SCHEMA_FILE_PATH).toString();

    // Get Contest Rating Changes Tool Constants
    public static final String GET_CONTEST_RATING_CHANGES_TOOL_NAME = "get_contest_rating_changes";
    public static final String GET_CONTEST_RATING_CHANGES_TOOL_DESCRIPTION = "Get rating changes for participants after a contest";
    public static final String GET_CONTEST_RATING_CHANGES_SCHEMA_FILE_PATH = "/schema/get_contest_rating_changes_request_schema.json";
    public static final String GET_CONTEST_RATING_CHANGES_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_CONTEST_RATING_CHANGES_SCHEMA_FILE_PATH).toString();

    // Get User Rating History Tool Constants
    public static final String GET_USER_RATING_HISTORY_TOOL_NAME = "get_user_rating_history";
    public static final String GET_USER_RATING_HISTORY_TOOL_DESCRIPTION = "Get rating history and progression for a specific user";
    public static final String GET_USER_RATING_HISTORY_SCHEMA_FILE_PATH = "/schema/get_user_rating_history_request_schema.json";
    public static final String GET_USER_RATING_HISTORY_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_USER_RATING_HISTORY_SCHEMA_FILE_PATH).toString();

    // Get Rated Users Tool Constants
    public static final String GET_RATED_USERS_TOOL_NAME = "get_rated_users";
    public static final String GET_RATED_USERS_TOOL_DESCRIPTION = "Get list of all users who participated in rated contests";
    public static final String GET_RATED_USERS_SCHEMA_FILE_PATH = "/schema/get_rated_users_request_schema.json";
    public static final String GET_RATED_USERS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_RATED_USERS_SCHEMA_FILE_PATH).toString();

    // Get Recent Submissions Tool Constants
    public static final String GET_RECENT_SUBMISSIONS_TOOL_NAME = "get_recent_submissions";
    public static final String GET_RECENT_SUBMISSIONS_TOOL_DESCRIPTION = "Get recent submissions across the platform";
    public static final String GET_RECENT_SUBMISSIONS_SCHEMA_FILE_PATH = "/schema/get_recent_submissions_request_schema.json";
    public static final String GET_RECENT_SUBMISSIONS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_RECENT_SUBMISSIONS_SCHEMA_FILE_PATH).toString();

    // Get Recent Actions Tool Constants
    public static final String GET_RECENT_ACTIONS_TOOL_NAME = "get_recent_actions";
    public static final String GET_RECENT_ACTIONS_TOOL_DESCRIPTION = "Get recent actions and activities on the platform";
    public static final String GET_RECENT_ACTIONS_SCHEMA_FILE_PATH = "/schema/get_recent_actions_request_schema.json";
    public static final String GET_RECENT_ACTIONS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_RECENT_ACTIONS_SCHEMA_FILE_PATH).toString();

    // Get User Blogs Tool Constants
    public static final String GET_USER_BLOGS_TOOL_NAME = "get_user_blogs";
    public static final String GET_USER_BLOGS_TOOL_DESCRIPTION = "Get blog entries written by a specific user";
    public static final String GET_USER_BLOGS_SCHEMA_FILE_PATH = "/schema/get_user_blogs_request_schema.json";
    public static final String GET_USER_BLOGS_SCHEMA = CommonUtils.loadSchemaJsonFromFile(GET_USER_BLOGS_SCHEMA_FILE_PATH).toString();

    // Parameter names for get_contests tool
    public static final String GYM = "gym";
    
    // Parameter names for contest tools
    public static final String CONTEST_ID = "contest_id";
    public static final String HANDLES = "handles";
    public static final String ROOM = "room";
    public static final String SHOW_UNOFFICIAL = "show_unofficial";
    
    // Parameter names for user tools
    public static final String ACTIVE_ONLY = "active_only";
    
    // Parameter names for recent actions/submissions
    public static final String MAX_COUNT = "max_count";
    public static final String PROBLEMSET_NAME = "problemset_name";
    
    // Common error messages
    public static final String ERROR_PREFIX = "❌ Error: ";
    public static final String HANDLE_REQUIRED_ERROR = "Handle is required and cannot be empty";
    public static final String CONTEST_ID_REQUIRED_ERROR = "Contest ID is required";
    public static final String USER_NOT_FOUND_ERROR = "User not found with handle: ";
    public static final String CODEFORCES_API_ERROR_PREFIX = "Failed to fetch data: ";
    public static final String INTERNAL_ERROR_PREFIX = "Internal error: ";
    
    // Common response headers and formatting
    public static final String CODEFORCES_USER_PROFILE_HEADER = "# Codeforces User Profile\n\n";
    public static final String BASIC_INFORMATION_HEADER = "## Basic Information\n";
    public static final String PROFILE_HEADER = "\n## Profile\n";
    public static final String LOCATION_ORG_HEADER = "\n## Location & Organization\n";
    public static final String COMPETITIVE_STATS_HEADER = "\n## Competitive Programming Stats\n";
    public static final String ACCOUNT_INFO_HEADER = "\n## Account Information\n";
    public static final String COMMUNITY_HEADER = "\n## Community\n";
    public static final String DATA_RETRIEVED_FOOTER = "\n---\n*Data retrieved from Codeforces API*";
    
    // Codeforces rank names
    public static final String RANK_LEGENDARY_GRANDMASTER = "Legendary Grandmaster";
    public static final String RANK_INTERNATIONAL_GRANDMASTER = "International Grandmaster";
    public static final String RANK_GRANDMASTER = "Grandmaster";
    public static final String RANK_INTERNATIONAL_MASTER = "International Master";
    public static final String RANK_MASTER = "Master";
    public static final String RANK_CANDIDATE_MASTER = "Candidate Master";
    public static final String RANK_EXPERT = "Expert";
    public static final String RANK_SPECIALIST = "Specialist";
    public static final String RANK_PUPIL = "Pupil";
    public static final String RANK_NEWBIE = "Newbie";
    
    // Rating thresholds
    public static final int LEGENDARY_GRANDMASTER_RATING = 3000;
    public static final int INTERNATIONAL_GRANDMASTER_RATING = 2600;
    public static final int GRANDMASTER_RATING = 2400;
    public static final int INTERNATIONAL_MASTER_RATING = 2300;
    public static final int MASTER_RATING = 2100;
    public static final int CANDIDATE_MASTER_RATING = 1900;
    public static final int EXPERT_RATING = 1600;
    public static final int SPECIALIST_RATING = 1400;
    public static final int PUPIL_RATING = 1200;
    
    // Default values
    public static final int DEFAULT_PROBLEMS_LIMIT = 20;
    public static final String NO_PROBLEMS_FOUND_MESSAGE = "No problems found matching your criteria. Try adjusting the tags or rating range.";
    public static final String PROBLEMS_SEARCH_HEADER = "# Codeforces Problems Search Results\n\n";
    public static final String SEARCH_CRITERIA_HEADER = "## Search Criteria\n";
    public static final String PROBLEMS_LIST_HEADER = "## Problems\n\n";
    public static final String CODEFORCES_CONTEST_URL = "https://codeforces.com/contest/";
    
    // "No data found" messages
    public static final String NO_SUBMISSIONS_FOUND_CONTEST = "🔍 No submissions found for contest ";
    public static final String NO_RATING_CHANGES_FOUND = "📊 No rating changes found for contest ";
    public static final String NO_RATED_USERS_FOUND = "👥 No rated users found";
    public static final String NO_RECENT_SUBMISSIONS_FOUND = "📝 No recent submissions found";
    public static final String NO_SUBMISSIONS_FOUND_USER = "🔍 No submissions found for user: ";
    public static final String NO_CONTESTS_FOUND = "🔍 No contests found";
    public static final String NO_BLOG_ENTRIES_FOUND = "📝 No blog entries found for user: ";
    public static final String NO_RATING_HISTORY_FOUND = "📊 No rating history found for user: ";
    public static final String NO_RECENT_ACTIONS_FOUND = "🔄 No recent actions found";
    
    // Additional messages
    public static final String CONTEST_NOT_RATED_MESSAGE = " (contest may not be rated or not finished yet)";
    public static final String USER_NO_RATED_CONTESTS_MESSAGE = " (user may not have participated in rated contests)";
    public static final String TRY_DIFFERENT_FILTERS_MESSAGE = " - try different filters";
    public static final String INVALID_TIMESTAMP = "Invalid timestamp";
    
    // Filter descriptions
    public static final String ACTIVE_USERS_FILTER = "Active users only (last month)";
    public static final String ALL_RATED_USERS_FILTER = "All rated users";
}
