package org.example.service;

import java.util.*;

public class QueryValidator {

    private final Map<String, Set<String>> schema = new LinkedHashMap<>();

    public QueryValidator() {
        initializeSchema();
    }

    // Каталог таблиц и их столбцов
    private void initializeSchema() {

        schema.put("users", Set.of(
                "id", "name", "email", "age",
                "status", "created_at", "department_id"
        ));

        schema.put("orders", Set.of(
                "id", "user_id", "total",
                "status", "created_at"
        ));

        schema.put("order_items", Set.of(
                "id", "order_id", "product_id",
                "quantity", "price"
        ));

        schema.put("products", Set.of(
                "id", "name", "price",
                "category_id", "supplier_id", "status"
        ));

        schema.put("categories", Set.of(
                "id", "name", "description"
        ));

        schema.put("payments", Set.of(
                "id", "order_id", "amount",
                "payment_method", "payment_date", "status"
        ));

        schema.put("employees", Set.of(
                "id", "name", "salary",
                "department_id", "manager_id"
        ));

        schema.put("departments", Set.of(
                "id", "name", "location"
        ));

        schema.put("suppliers", Set.of(
                "id", "name", "email", "phone"
        ));

        schema.put("customers", Set.of(
                "id", "name", "email", "address"
        ));
    }

    // Проверка существования таблицы
    public boolean tableExists(String table) {
        return schema.containsKey(table.toLowerCase());
    }

    // Проверка существования столбца
    public boolean columnExists(String table, String column) {

        Set<String> columns = schema.get(table.toLowerCase());

        if (columns == null) {
            return false;
        }

        return columns.contains(column.toLowerCase());
    }

    // Получение столбцов таблицы
    public Set<String> getColumns(String table) {

        Set<String> columns = schema.get(table.toLowerCase());

        if (columns == null) {
            throw new IllegalArgumentException(
                    "Table does not exist: " + table
            );
        }

        return new LinkedHashSet<>(columns);
    }

    // Получение всех таблиц
    public Set<String> getTables() {
        return new LinkedHashSet<>(schema.keySet());
    }

    // Проверка существования таблицы и столбца
    public void validateColumn(String table, String column) {

        if (!tableExists(table)) {
            throw new IllegalArgumentException(
                    "Unknown table: " + table
            );
        }

        if (!columnExists(table, column)) {
            throw new IllegalArgumentException(
                    "Unknown column: " + table + "." + column
            );
        }
    }

    // Проверка соединения таблиц
    public void validateJoin(
            String leftTable,
            String leftColumn,
            String rightTable,
            String rightColumn
    ) {

        validateColumn(leftTable, leftColumn);

        validateColumn(rightTable, rightColumn);
    }
}