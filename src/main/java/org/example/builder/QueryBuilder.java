package org.example.builder;

import org.example.model.Join;
import org.example.model.OrderBy;
import org.example.model.Condition;
import org.example.model.ConditionGroup;
import org.example.model.AggregateFunction;
import org.example.query.Subquery;
import org.example.query.CTE;

public interface QueryBuilder {

    QueryBuilder with(CTE cte);

    QueryBuilder select(String... columns);

    QueryBuilder selectAggregate(
            AggregateFunction function,
            String column,
            String alias
    );

    QueryBuilder from(String table, String alias);

    QueryBuilder join(Join join);

    QueryBuilder where(Condition condition);

    QueryBuilder whereGroup(ConditionGroup group);

    QueryBuilder whereInSubquery(
            String column,
            Subquery subquery,
            String logic
    );

    QueryBuilder groupBy(String... columns);

    QueryBuilder having(Condition condition);

    QueryBuilder orderBy(OrderBy orderBy);

    QueryBuilder limit(int limit);

    QueryBuilder offset(int offset);

    String build();
}