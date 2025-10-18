package org.leetcodeapi.requests;

import org.leetcodeapi.Queries;

import java.util.HashMap;

public class RequestFactory {

    public static GraphQLRequest createProblemListRequest(int limit, int skip) {
        return new GraphQLRequest(Queries.PROBLEM_LIST)
                .addVariable("categorySlug", "")
                .addVariable("limit", limit)
                .addVariable("skip", skip)
                .addVariable("filters", new HashMap<>());
    }

    public static GraphQLRequest createUserInfoRequest(String username) {
        return new GraphQLRequest(Queries.USER_INFO)
                .addVariable("username", username);
    }
}