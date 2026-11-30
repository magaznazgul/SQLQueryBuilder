package org.example.builder;

import org.example.model.*;
import org.example.query.CTE;
import org.example.query.Subquery;

import java.util.List;

public class QueryDirector {

    // Построение сложного SQL-запроса
    public SQLQueryBuilder createComplexQuery() {

        SQLQueryBuilder builder = new SQLQueryBuilder();

        // 1. CTE
        CTE recentOrders = new CTE(
                "recent_orders",
                "SELECT user_id, total FROM orders WHERE total > ?",
                List.of(1000)
        );

        builder.with(recentOrders);

        // 2. SELECT
        builder.select(
                "u.id",
                "u.name",
                "u.email"
        );

        // 3. Aggregate functions
        builder.selectAggregate(
                AggregateFunction.COUNT,
                "ro.user_id",
                "order_count"
        );

        builder.selectAggregate(
                AggregateFunction.SUM,
                "ro.total",
                "total_spent"
        );

        // 4. FROM
        builder.from("users", "u");

        // 5. INNER JOIN
        builder.join(new Join(
                JoinType.INNER_JOIN,
                "recent_orders",
                "ro",
                "u.id",
                "ro.user_id"
        ));

        // 6. LEFT JOIN
        builder.join(new Join(
                JoinType.LEFT_JOIN,
                "departments",
                "d",
                "u.department_id",
                "d.id"
        ));

        // 7. Nested WHERE
        ConditionGroup group = new ConditionGroup("AND");

        group.addCondition(new Condition(
                "u.age",
                ">",
                18,
                "AND"
        ));

        group.addCondition(new Condition(
                "u.status",
                "=",
                "ACTIVE",
                "OR"
        ));

        builder.whereGroup(group);

        // 8. Subquery
        Subquery departmentSubquery = new Subquery(
                "SELECT id FROM departments WHERE location = ?",
                List.of("Almaty")
        );

        builder.whereInSubquery(
                "u.department_id",
                departmentSubquery,
                "AND"
        );

        // 9. GROUP BY
        builder.groupBy(
                "u.id",
                "u.name",
                "u.email"
        );

        // 10. HAVING
        builder.having(new Condition(
                "COUNT(ro.user_id)",
                ">",
                2,
                "AND"
        ));

        // 11. ORDER BY
        builder.orderBy(new OrderBy(
                "total_spent",
                "DESC"
        ));

        builder.orderBy(new OrderBy(
                "u.name",
                "ASC"
        ));

        // 12. LIMIT and OFFSET
        builder.limit(20);
        builder.offset(0);

        return builder;
    }
}