package com.github.saphyra.apphub.lib.config.liquibase;

import com.github.saphyra.apphub.api.platform.monitoring.model.AggregationStrategy;
import com.github.saphyra.apphub.api.platform.monitoring.model.Feature;
import com.github.saphyra.apphub.api.platform.monitoring.model.MetricPropertyModel;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBean;
import com.github.saphyra.apphub.lib.monitoring.core.MetricRegistry;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.Table;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.core.ResolvableType;
import org.springframework.data.repository.CrudRepository;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
public class TableSizeMonitoringReporter {
    private static final String KEY_COUNT = "count";

    private final MetricRegistry metricRegistry;
    private final ExecutorServiceBean executorServiceBean;
    private final List<CrudRepository<?, ?>> repositories;

    @Scheduled(cron = "${interval.monitoring.tableSize}")
    @PostConstruct
    void reportRepositorySize() {
        executorServiceBean.execute(() -> repositories.forEach(this::reportSize));
    }

    private void reportSize(CrudRepository<?, ?> crudRepository) {
        getTableName(crudRepository)
            .ifPresent(tableName -> {
                reportSize(tableName, crudRepository.count());
            });
    }

    private void reportSize(String tableName, long size) {
        log.info("Record count of table {}: {}", tableName, size);

        List<MetricPropertyModel> properties = List.of(
            MetricPropertyModel.builder()
                .key(KEY_COUNT)
                .value((double) size)
                .aggregationStrategy(AggregationStrategy.MAX)
                .build()
        );

        metricRegistry.reportMetric(Feature.DB_TABLE_SIZE, tableName, properties);
    }

    private Optional<String> getTableName(CrudRepository<?, ?> crudRepository) {
        Class<?> entityClass = Arrays.stream(AopProxyUtils.proxiedUserInterfaces(crudRepository))
            .filter(CrudRepository.class::isAssignableFrom)
            .map(repositoryInterface -> ResolvableType.forClass(repositoryInterface)
                .as(CrudRepository.class)
                .getGeneric(0)
                .resolve())
            .filter(Objects::nonNull)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Cannot resolve repository entity type"));

        Table table = entityClass.getAnnotation(Table.class);
        if (table == null || table.name().isBlank()) {
            log.warn("{} has no @Table annotation with attribute name", entityClass.getName());
            return Optional.empty();
        }

        return Optional.of(table.name());
    }
}
