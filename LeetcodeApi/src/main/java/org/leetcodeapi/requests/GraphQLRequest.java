package org.leetcodeapi.requests;

import java.util.HashMap;
import java.util.Map;

public class GraphQLRequest {

    private final String query;
    private final Map<String, Object> variables;

    public GraphQLRequest(String query) {
        this.query = query;
        this.variables = new HashMap<>();
    }

    public GraphQLRequest(String query, Map<String, Object> variables) {
        this.query = query;
        this.variables = variables;
    }

    public String getQuery() {
        return query;
    }

    public Map<String, Object> getVariables() {
        return variables;
    }

    public GraphQLRequest addVariable(String key, Object value) {
        variables.put(key, value);
        return this;
    }
}