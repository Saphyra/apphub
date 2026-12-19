package com.github.saphyra.apphub.lib.sql_builder.query;

import com.github.saphyra.apphub.lib.sql_builder.column.Column;
import com.github.saphyra.apphub.lib.sql_builder.column.DefaultColumn;
import com.github.saphyra.apphub.lib.sql_builder.condition.Condition;
import com.github.saphyra.apphub.lib.sql_builder.core.SegmentProvider;
import com.github.saphyra.apphub.lib.sql_builder.keyword.Except;
import com.github.saphyra.apphub.lib.sql_builder.operation.Equation;
import com.github.saphyra.apphub.lib.sql_builder.table.Table;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.nonNull;

public class SelectQuery extends AbstractQuery<SelectQuery> {
    private final List<Column> columns = new ArrayList<>();
    private final List<Join> joins = new ArrayList<>();
    private final List<Except> excepts = new ArrayList<>();
    private Column groupBy;

    @Override
    public String build() {
        List<String> segments = new ArrayList<>();

        segments.add("SELECT");

        String columnString = columns.stream()
            .map(SegmentProvider::get)
            .collect(Collectors.joining(", "));
        segments.add(columnString);

        segments.add("FROM");
        segments.add(from.get());

        joins.forEach(join -> segments.add(join.get()));

        if (nonNull(groupBy)) {
            segments.add("GROUP BY");
            String groupBySegment = groupBy.get();
            segments.add(groupBySegment);
        }

        if (!conditions.isEmpty()) {
            segments.add("WHERE");
        }

        conditions.forEach(segmentProvider -> segments.add(segmentProvider.get()));

        excepts.forEach(except -> segments.add(except.get()));

        if (nonNull(orderBy)) {
            segments.add(orderBy.get());
        }

        if (nonNull(limit)) {
            segments.add("LIMIT %s".formatted(limit));

            segments.add("OFFSET %s".formatted(offset));
        }

        return String.join(" ", segments);
    }

    public SelectQuery column(Column column) {
        columns.add(column);
        return this;
    }

    public SelectQuery columns(Column... columns) {
        this.columns.addAll(Arrays.asList(columns));

        return this;
    }

    public SelectQuery columns(String... columnNames) {
        Arrays.stream(columnNames)
            .forEach(this::column);
        return this;
    }

    public SelectQuery column(String columnName) {
        columns.add(new DefaultColumn(columnName));
        return this;
    }

    public SelectQuery innerJoin(Table table, Column column1, Column column2) {
        joins.add(new Join(JoinType.INNER, table, List.of(new Equation(column1, column2))));

        return this;
    }

    public SelectQuery innerJoin(Table table, Condition... equations) {
        joins.add(new Join(JoinType.INNER, table, Arrays.asList(equations)));

        return this;
    }

    public SelectQuery leftJoin(Table table, Column column1, Column column2) {
        joins.add(new Join(JoinType.LEFT, table, List.of(new Equation(column1, column2))));

        return this;
    }

    public SelectQuery groupBy(Column column) {
        this.groupBy = column;

        return this;
    }

    public SelectQuery except(SelectQuery except) {
        this.excepts.add(new Except(except));

        return this;
    }

    @RequiredArgsConstructor
    enum JoinType {
        LEFT("LEFT JOIN"),
        INNER("INNER JOIN"),
        ;

        private final String value;
    }

    @AllArgsConstructor
    static class Join implements SegmentProvider {
        private final JoinType joinType;
        private final Table table;
        private final List<Condition> conditions;

        @Override
        public String get() {
            return "%s %s ON %s".formatted(joinType.value, table.get(), conditions.stream().map(Condition::get).collect(Collectors.joining(" AND ")));
        }
    }
}
