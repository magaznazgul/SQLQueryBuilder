package org.example.model;

import java.util.ArrayList;
import java.util.List;

public class ConditionGroup {

    private final String logic;
    private final List<Object> conditions = new ArrayList<>();

    public ConditionGroup(String logic) {

        if (!logic.equalsIgnoreCase("AND")
                && !logic.equalsIgnoreCase("OR")) {
            throw new IllegalArgumentException("Invalid logic");
        }

        this.logic = logic.toUpperCase();
    }

    public ConditionGroup addCondition(Condition condition) {
        conditions.add(condition);
        return this;
    }

    public ConditionGroup addGroup(ConditionGroup group) {
        conditions.add(group);
        return this;
    }

    public String getLogic() {
        return logic;
    }

    public List<Object> getConditions() {
        return new ArrayList<>(conditions);
    }
}