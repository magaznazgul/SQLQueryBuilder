package org.example.model;

public class OrderBy {

    private final String column;
    private final String direction;

    public OrderBy(String column, String direction) {
        this.column = column;
        this.direction = direction;
    }

    public String getColumn() {
        return column;
    }

    public String getDirection() {
        return direction;
    }
}