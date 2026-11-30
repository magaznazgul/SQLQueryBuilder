package org.example.service;

import org.example.builder.SQLQueryBuilder;

import java.util.List;

public class SQLGenerator {

    private final SQLQueryBuilder builder;

    public SQLGenerator(SQLQueryBuilder builder) {

        if (builder == null) {
            throw new IllegalArgumentException(
                    "Builder cannot be null"
            );
        }

        this.builder = builder;
    }

    // Генерация SQL-запроса
    public String generate() {
        return builder.build();
    }

    // Получение параметров запроса
    public List<Object> getParameters() {
        return builder.getParameters();
    }

    // Генерация полного результата
    public String generateFullResult() {

        StringBuilder result = new StringBuilder();

        result.append("========== GENERATED SQL ==========\n\n");

        result.append(generate());

        result.append("\n\n========== QUERY PARAMETERS ==========\n");

        List<Object> parameters = getParameters();

        if (parameters.isEmpty()) {
            result.append("No parameters");
        } else {
            for (int i = 0; i < parameters.size(); i++) {
                result.append(i + 1)
                        .append(". ")
                        .append(parameters.get(i))
                        .append("\n");
            }
        }

        return result.toString();
    }
}