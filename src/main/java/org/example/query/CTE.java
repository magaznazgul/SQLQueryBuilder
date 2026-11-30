package org.example.query;

import java.util.ArrayList;
import java.util.List;

public class CTE {

    private final String name;
    private final String query;
    private final List<Object> parameters;

    public CTE(String name, String query, List<Object> parameters) {

        if (name == null || !name.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new IllegalArgumentException("Invalid CTE name");
        }

        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("CTE query cannot be empty");
        }

        this.name = name;
        this.query = query;
        this.parameters = new ArrayList<>(parameters);
    }

    public String getName() {
        return name;
    }

    public String getQuery() {
        return query;
    }

    public List<Object> getParameters() {
        return new ArrayList<>(parameters);
    }

    public String build() {
        return name + " AS (" + query + ")";
    }
}