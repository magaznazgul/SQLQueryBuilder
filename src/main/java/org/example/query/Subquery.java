package org.example.query;

import java.util.ArrayList;
import java.util.List;

public class Subquery {

    private final String sql;
    private final List<Object> parameters;

    public Subquery(String sql, List<Object> parameters) {

        if (sql == null || sql.isBlank()) {
            throw new IllegalArgumentException("Subquery cannot be empty");
        }

        this.sql = sql;
        this.parameters = new ArrayList<>(parameters);
    }

    public String getSql() {
        return sql;
    }

    public List<Object> getParameters() {
        return new ArrayList<>(parameters);
    }

    public String build() {
        return "(" + sql + ")";
    }
}