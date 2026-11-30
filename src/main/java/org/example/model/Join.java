package org.example.model;

public class Join {

    private final JoinType type;
    private final String table;
    private final String alias;
    private final String leftColumn;
    private final String rightColumn;

    public Join(
            JoinType type,
            String table,
            String alias,
            String leftColumn,
            String rightColumn
    ) {
        this.type = type;
        this.table = table;
        this.alias = alias;
        this.leftColumn = leftColumn;
        this.rightColumn = rightColumn;
    }

    public JoinType getType() {
        return type;
    }

    public String getTable() {
        return table;
    }

    public String getAlias() {
        return alias;
    }

    public String getLeftColumn() {
        return leftColumn;
    }

    public String getRightColumn() {
        return rightColumn;
    }

    public String build() {
        StringBuilder sql = new StringBuilder();

        sql.append(type.getSql())
                .append(" ")
                .append(table);

        if (alias != null && !alias.isBlank()) {
            sql.append(" ").append(alias);
        }

        if (type != JoinType.CROSS_JOIN) {
            sql.append(" ON ")
                    .append(leftColumn)
                    .append(" = ")
                    .append(rightColumn);
        }

        return sql.toString();
    }
}