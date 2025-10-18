package org.leetcodeapi;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.leetcodeapi.models.Question;
import org.leetcodeapi.models.User.UserProfile;
import org.leetcodeapi.requests.GraphQLRequest;
import org.leetcodeapi.requests.RequestFactory;
import org.leetcodeapi.responses.ProblemListResponse;
import org.leetcodeapi.responses.UserProfileResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class LeetCodeClient {

    private static final String GRAPHQL_URL = "https://leetcode.com/graphql/";
    private final OkHttpClient httpClient;
    private final ObjectMapper mapper;

    public LeetCodeClient() {
        this.httpClient = new OkHttpClient();
        this.mapper = new ObjectMapper();
    }

    private <T> T executeQuery(GraphQLRequest request, Class<T> responseType) throws IOException {
        String jsonBody = mapper.writeValueAsString(Map.of(
                "query", request.getQuery(),
                "variables", request.getVariables()
        ));

        RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json"));

        Request httpRequest = new Request.Builder()
                .url(GRAPHQL_URL)
                .post(body)
                .addHeader("User-Agent", "LeetCode API Client")
                .addHeader("Accept", "application/json")
                .addHeader("Content-Type", "application/json")
                .addHeader("Origin", "https://leetcode.com")
                .addHeader("Referer", "https://leetcode.com")
                .build();

        try (Response response = httpClient.newCall(httpRequest).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected HTTP " + response);
            }
            String resBody = response.body().string();
            JsonNode dataNode = mapper.readTree(resBody).get("data");
            return mapper.treeToValue(dataNode, responseType);
        }
    }

    public List<Question> getProblemsetQuestions(int limit, int skip) throws IOException {
        GraphQLRequest request = RequestFactory.createProblemListRequest(limit, skip);
        ProblemListResponse response = executeQuery(request, ProblemListResponse.class);
        return response.getProblemsetQuestionList().getQuestions();
    }

    public UserProfile getUserInfo(String username) throws IOException {
        GraphQLRequest request = RequestFactory.createUserInfoRequest(username);
        UserProfileResponse response = executeQuery(request, UserProfileResponse.class);
        return response.getMatchedUser();
    }
}