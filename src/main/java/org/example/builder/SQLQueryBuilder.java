package org.example.builder;

import org.example.model.*;
import org.example.query.CTE;
import org.example.query.Subquery;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SQLQueryBuilder implements QueryBuilder {

    private final List<CTE> ctes = new ArrayList<>();
    private final List<String> selectedColumns = new ArrayList<>();
    private final List<Join> joins = new ArrayList<>();
    private final List<Object> conditions = new ArrayList<>();
    private final List<String> groupByColumns = new ArrayList<>();
    private final List<Condition> havingConditions = new ArrayList<>();
    private final List<OrderBy> orderByList = new ArrayList<>();
    private final List<Object> parameters = new ArrayList<>();

    private String table;
    private String tableAlias;

    private Integer limitValue;
    private Integer offsetValue;

    // CTE
    @Override
    public QueryBuilder with(CTE cte) {
        if (cte == null) {
            throw new IllegalArgumentException("CTE cannot be null");
        }

        ctes.add(cte);
        return this;
    }

    // SELECT
    @Override
    public QueryBuilder select(String... columns) {

        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException(
                    "At least one column is required"
            );
        }

        for (String column : columns) {
            validateIdentifier(column);
            selectedColumns.add(column);
        }

        return this;
    }

    // Aggregate functions
    @Override
    public QueryBuilder selectAggregate(
            AggregateFunction function,
            String column,
            String alias
    ) {

        if (function == null) {
            throw new IllegalArgumentException(
                    "Aggregate function cannot be null"
            );
        }

        validateIdentifier(column);
        validateIdentifier(alias);

        selectedColumns.add(
                function.name() + "(" + column + ") AS " + alias
        );

        return this;
    }

    // FROM
    @Override
    public QueryBuilder from(String table, String alias) {

        validateIdentifier(table);

        this.table = table;

        if (alias != null && !alias.isBlank()) {
            validateIdentifier(alias);
        }

        this.tableAlias = alias;

        return this;
    }

    // JOIN
    @Override
    public QueryBuilder join(Join join) {

        if (join == null) {
            throw new IllegalArgumentException(
                    "Join cannot be null"
            );
        }

        validateIdentifier(join.getTable());

        if (join.getType() != JoinType.CROSS_JOIN) {
            validateIdentifier(join.getLeftColumn());
            validateIdentifier(join.getRightColumn());
        }

        joins.add(join);

        return this;
    }

    // WHERE
    @Override
    public QueryBuilder where(Condition condition) {

        validateCondition(condition);

        conditions.add(condition);

        return this;
    }

    // Nested WHERE
    @Override
    public QueryBuilder whereGroup(ConditionGroup group) {

        if (group == null || group.getConditions().isEmpty()) {
            throw new IllegalArgumentException(
                    "Condition group cannot be empty"
            );
        }

        conditions.add(group);

        return this;
    }

    // WHERE IN SUBQUERY
    @Override
    public QueryBuilder whereInSubquery(
            String column,
            Subquery subquery,
            String logic
    ) {

        validateIdentifier(column);

        if (subquery == null) {
            throw new IllegalArgumentException(
                    "Subquery cannot be null"
            );
        }

        if (!isValidLogic(logic)) {
            throw new IllegalArgumentException(
                    "Logic must be AND or OR"
            );
        }

        conditions.add(
                new Condition(
                        column,
                        "IN",
                        subquery,
                        logic
                )
        );

        return this;
    }

    // GROUP BY
    @Override
    public QueryBuilder groupBy(String... columns) {

        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException(
                    "GROUP BY requires columns"
            );
        }

        for (String column : columns) {
            validateIdentifier(column);
            groupByColumns.add(column);
        }

        return this;
    }

    // HAVING
    @Override
    public QueryBuilder having(Condition condition) {

        validateCondition(condition);

        havingConditions.add(condition);

        return this;
    }

    // ORDER BY
    @Override
    public QueryBuilder orderBy(OrderBy orderBy) {

        if (orderBy == null) {
            throw new IllegalArgumentException(
                    "OrderBy cannot be null"
            );
        }

        validateIdentifier(orderBy.getColumn());

        String direction = orderBy.getDirection().toUpperCase();

        if (!direction.equals("ASC") && !direction.equals("DESC")) {
            throw new IllegalArgumentException(
                    "Invalid sorting direction"
            );
        }

        orderByList.add(orderBy);

        return this;
    }

    // LIMIT
    @Override
    public QueryBuilder limit(int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException(
                    "LIMIT cannot be negative"
            );
        }

        limitValue = limit;

        return this;
    }

    // OFFSET
    @Override
    public QueryBuilder offset(int offset) {

        if (offset < 0) {
            throw new IllegalArgumentException(
                    "OFFSET cannot be negative"
            );
        }

        offsetValue = offset;

        return this;
    }

    // BUILD SQL
    @Override
    public String build() {

        if (table == null) {
            throw new IllegalStateException(
                    "FROM clause is required"
            );
        }

        if (selectedColumns.isEmpty()) {
            throw new IllegalStateException(
                    "SELECT clause is required"
            );
        }

        parameters.clear();

        StringBuilder sql = new StringBuilder();

        // WITH / CTE
        if (!ctes.isEmpty()) {

            sql.append("WITH ");

            List<String> cteParts = new ArrayList<>();

            for (CTE cte : ctes) {

                cteParts.add(cte.build());

                parameters.addAll(cte.getParameters());
            }

            sql.append(String.join(", ", cteParts));
            sql.append("\n");
        }

        // SELECT
        sql.append("SELECT ")
                .append(String.join(", ", selectedColumns));

        // FROM
        sql.append("\nFROM ")
                .append(table);

        if (tableAlias != null && !tableAlias.isBlank()) {
            sql.append(" ").append(tableAlias);
        }

        // JOIN
        for (Join join : joins) {
            sql.append("\n")
                    .append(join.build());
        }

        // WHERE
        if (!conditions.isEmpty()) {

            sql.append("\nWHERE ");

            for (int i = 0; i < conditions.size(); i++) {

                Object item = conditions.get(i);

                if (i > 0) {
                    sql.append(" ")
                            .append(getLogic(item))
                            .append(" ");
                }

                sql.append(renderCondition(item));
            }
        }

        // GROUP BY
        if (!groupByColumns.isEmpty()) {

            sql.append("\nGROUP BY ")
                    .append(String.join(", ", groupByColumns));
        }

        // HAVING
        if (!havingConditions.isEmpty()) {

            sql.append("\nHAVING ");

            for (int i = 0; i < havingConditions.size(); i++) {

                Condition condition = havingConditions.get(i);

                if (i > 0) {
                    sql.append(" ")
                            .append(condition.getLogic())
                            .append(" ");
                }

                sql.append(renderCondition(condition));
            }
        }

        // ORDER BY
        if (!orderByList.isEmpty()) {

            sql.append("\nORDER BY ");

            List<String> parts = new ArrayList<>();

            for (OrderBy order : orderByList) {

                parts.add(
                        order.getColumn() + " " +
                                order.getDirection().toUpperCase()
                );
            }

            sql.append(String.join(", ", parts));
        }

        // LIMIT
        if (limitValue != null) {
            sql.append("\nLIMIT ").append(limitValue);
        }

        // OFFSET
        if (offsetValue != null) {
            sql.append(" OFFSET ").append(offsetValue);
        }

        sql.append(";");

        return sql.toString();
    }

    // Render conditions and nested groups
    private String renderCondition(Object item) {

        if (item instanceof ConditionGroup group) {

            List<String> parts = new ArrayList<>();

            List<Object> groupConditions = group.getConditions();

            for (int i = 0; i < groupConditions.size(); i++) {

                Object child = groupConditions.get(i);

                if (i > 0) {
                    parts.add(getLogic(child));
                }

                parts.add(renderCondition(child));
            }

            return "(" + String.join(" ", parts) + ")";
        }

        if (item instanceof Condition condition) {

            validateCondition(condition);

            String column = condition.getColumn();
            String operator = condition.getOperator().toUpperCase();

            if (condition.getValue() instanceof Subquery subquery) {

                parameters.addAll(subquery.getParameters());

                return column + " " + operator + " " + subquery.build();
            }

            parameters.add(condition.getValue());

            return column + " " + operator + " ?";
        }

        throw new IllegalArgumentException(
                "Unsupported condition type"
        );
    }

    // Get logical operator
    private String getLogic(Object item) {

        if (item instanceof Condition condition) {
            return condition.getLogic().toUpperCase();
        }

        if (item instanceof ConditionGroup group) {
            return group.getLogic();
        }

        throw new IllegalArgumentException("Unknown condition");
    }

    // Validate condition
    private void validateCondition(Condition condition) {
        if (condition == null) {
            throw new IllegalArgumentException("Condition cannot be null");
        }

        validateConditionColumn(condition.getColumn());

        List<String> allowedOperators = Arrays.asList(
                "=", "!=", ">", "<", ">=", "<=",
                "LIKE", "IN", "NOT IN"
        );

        if (!allowedOperators.contains(condition.getOperator().toUpperCase())) {
            throw new IllegalArgumentException("Invalid SQL operator");
        }

        if (!isValidLogic(condition.getLogic())) {
            throw new IllegalArgumentException("Logic must be AND or OR");
        }
    }

    private void validateConditionColumn(String column) {

        if (column == null || column.isBlank()) {
            throw new IllegalArgumentException("Column cannot be empty");
        }

        // Обычное имя столбца
        try {
            validateIdentifier(column);
            return;
        } catch (IllegalArgumentException ignored) {
            // Проверяем, не является ли выражение агрегатной функцией
        }

        // Разрешённые агрегатные выражения
        String aggregatePattern =
                "(?i)(COUNT|SUM|AVG|MIN|MAX)\\(([a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)*|\\*)\\)";

        if (!column.matches(aggregatePattern)) {
            throw new IllegalArgumentException(
                    "Invalid SQL column or aggregate expression: " + column
            );
        }
    }

    private boolean isValidLogic(String logic) {

        return logic != null &&
                (logic.equalsIgnoreCase("AND")
                        || logic.equalsIgnoreCase("OR"));
    }

    // Validate SQL identifiers
    private void validateIdentifier(String identifier) {

        if (identifier == null ||
                !identifier.matches(
                        "[a-zA-Z_][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)*"
                )) {

            throw new IllegalArgumentException(
                    "Invalid SQL identifier: " + identifier
            );
        }
    }

    // Get parameters
    public List<Object> getParameters() {
        return new ArrayList<>(parameters);
    }
}