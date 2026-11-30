package org.example;

import org.example.builder.QueryDirector;
import org.example.builder.SQLQueryBuilder;
import org.example.service.SQLGenerator;

public class QueryTest {

    public static void main(String[] args) {

        QueryDirector director = new QueryDirector();

        SQLQueryBuilder builder = director.createComplexQuery();

        SQLGenerator generator = new SQLGenerator(builder);

        System.out.println(generator.generateFullResult());
    }
}