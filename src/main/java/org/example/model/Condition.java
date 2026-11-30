package org.example.model;

public class Condition {

    private final String column;
    private final String operator;
    private final Object value;
    private final String logic;

    public Condition(
            String column,
            String operator,
            Object value,
            String logic
    ) {
        this.column = column;
        this.operator = operator;
        this.value = value;
        this.logic = logic;
    }

    public String getColumn() {
        return column;
    }

    public String getOperator() {
        return operator;
    }

    public Object getValue() {
        return value;
    }

    public String getLogic() {
        return logic;
    }
}