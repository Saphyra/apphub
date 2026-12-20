package com.github.saphyra.apphub.service.feature.elite_base.processor.migration.migrator;

import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.common_domain.TriWrapper;
import com.github.saphyra.apphub.lib.common_util.collection.CollectionUtils;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBean;
import com.github.saphyra.apphub.lib.concurrency.FutureWrapper;
import com.github.saphyra.apphub.lib.error_report.ErrorReporterService;
import com.github.saphyra.apphub.lib.sql_builder.SqlBuilder;
import com.github.saphyra.apphub.lib.sql_builder.table.QualifiedTable;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.ObjectType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.last_update.LastUpdatePartitionCreator;
import com.google.common.collect.Lists;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_EXTERNAL_REFERENCE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_LAST_UPDATE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_OBJECT_TYPE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_LAST_UPDATE_V2;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_LAST_UPDATE_V3;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.migration.MigratorConstants.MAX_BATCH_SIZE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.util.Utils.measuredOperation;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
class LastUpdateMigrator {
    //Ensure migration runs after LastUpdate partition is created
    @SuppressWarnings("unused")
    private final LastUpdatePartitionCreator lastUpdatePartitionCreator;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final ErrorReporterService errorReporterService;
    private final ExecutorServiceBean executorServiceBean;

    @PostConstruct
    void migrate() {
        log.info("Migrating LastUpdate to V3...");

        int totalCount = 0;
        AtomicReference<RuntimeException> saveFailure = new AtomicReference<>();
        try (ThreadPoolExecutor executor = new ThreadPoolExecutor(
            4, 4, 0, TimeUnit.MILLISECONDS, new SynchronousQueue<>(),
            (task, pool) -> {
                try {
                    pool.getQueue().put(task);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RejectedExecutionException("Interrupted while waiting for a save worker", e);
                }
            }
        )) {
            List<TriWrapper<String, String, Map<String, Object>>> batch;
            do {
                if (saveFailure.get() != null) {
                    throw new IllegalStateException("Failed to save a migration batch", saveFailure.get());
                }
                batch = measuredOperation(() -> fetchBatch(), "Fetching batch took {} ms");
                totalCount += batch.size();

                if (!batch.isEmpty()) {
                    List<List<TriWrapper<String, String, Map<String, Object>>>> batches = Lists.partition(batch, MAX_BATCH_SIZE);
                    List<FutureWrapper<Void>> futures = batches
                        .stream()
                        .map(b -> {
                            return executorServiceBean.execute(() -> {
                                executor.execute(() -> {
                                    try {
                                        measuredOperation(() -> save(b), "Saving batch took {} ms");
                                    } catch (RuntimeException e) {
                                        saveFailure.compareAndSet(null, e);
                                        errorReporterService.report("Failed to save migration batch", e);
                                    }
                                });
                                measuredOperation(() -> delete(b), "Deleting batch took {} ms");
                            });
                        })
                        .toList();

                    futures.forEach(f -> f.get().getOrThrow());
                    log.info("Submitted and deleted batch of size {}. Total: {}", batch.size(), totalCount);
                }
            } while (!batch.isEmpty());
        }

        if (saveFailure.get() != null) {
            throw new IllegalStateException("Failed to save a migration batch", saveFailure.get());
        }

        log.info("{} records are migrated to LastUpdate V3", totalCount);
    }

    private void delete(List<TriWrapper<String, String, Map<String, Object>>> batch) {
        String sql = "DELETE FROM %s.%s WHERE %s = :%s AND %s = :%s".formatted(
            SCHEMA,
            TABLE_LAST_UPDATE_V2,
            COLUMN_EXTERNAL_REFERENCE, COLUMN_EXTERNAL_REFERENCE,
            COLUMN_OBJECT_TYPE, COLUMN_OBJECT_TYPE
        );

        try {
            jdbcTemplate.batchUpdate(
                sql,
                batch.stream()
                    .map(tw -> Map.<String, Object>of(
                        COLUMN_EXTERNAL_REFERENCE, tw.getEntity1(),
                        COLUMN_OBJECT_TYPE, tw.getEntity2()
                    ))
                    .toArray(Map[]::new)
            );
        } catch (Exception e) {
            errorReporterService.report("Failed to execute SQL: " + sql, e);
        }
    }


    private void save(List<TriWrapper<String, String, Map<String, Object>>> batch) {
        List<TriWrapper<String, String, Map<String, Object>>> derived = batch.stream()
            .flatMap(tw -> {
                ObjectType originalObjectType = ObjectType.valueOf(tw.getEntity2());
                // If the original object type is deprecated, we need to derive the new object types from it. (E.g. COMMODITY -> STATION_COMMODITY, FC_COMMODITY)
                List<ObjectType> derivedObjectTypes = ObjectType.DEPRECATED_OBJECT_TYPE_MAPPING.getOrDefault(originalObjectType, List.of(originalObjectType));

                return derivedObjectTypes.stream()
                    .map(derivedObjectType -> {
                        Map<String, Object> derivedEntity = new HashMap<>(tw.getEntity3());
                        derivedEntity.put(COLUMN_OBJECT_TYPE, derivedObjectType.name());
                        return new TriWrapper<>(tw.getEntity1(), derivedObjectType.name(), derivedEntity);
                    });
            })
            .toList();

        List<Map<String, Object>> entities = derived.stream()
            .map(TriWrapper::getEntity3)
            .toList();
        saveEntities(entities);
    }

    private void saveEntities(List<Map<String, Object>> entities) {
        if (entities.isEmpty()) {
            return;
        }

        String sql = SqlBuilder.insert(new QualifiedTable(SCHEMA, TABLE_LAST_UPDATE_V3), entities.getFirst().keySet()).build();
        try {
            jdbcTemplate.batchUpdate(
                sql,
                entities.toArray(Map[]::new)
            );
        } catch (Exception e) {
            errorReporterService.report("Failed to execute SQL: " + sql, e);
        }
    }

    private List<TriWrapper<String, String, Map<String, Object>>> fetchBatch() {
        String sql = SqlBuilder.select()
            .columns(COLUMN_EXTERNAL_REFERENCE, COLUMN_OBJECT_TYPE, COLUMN_LAST_UPDATE)
            .from(new QualifiedTable(SCHEMA, TABLE_LAST_UPDATE_V2))
            .limit(MAX_BATCH_SIZE * 20)
            .build();

        return jdbcTemplate.query(
            sql,
            rs -> {
                List<TriWrapper<String, String, Map<String, Object>>> result = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> map = CollectionUtils.toMap(
                        new BiWrapper<>(COLUMN_EXTERNAL_REFERENCE, rs.getString(COLUMN_EXTERNAL_REFERENCE)),
                        new BiWrapper<>(COLUMN_OBJECT_TYPE, rs.getString(COLUMN_OBJECT_TYPE)),
                        new BiWrapper<>(COLUMN_LAST_UPDATE, rs.getString(COLUMN_LAST_UPDATE))
                    );

                    result.add(new TriWrapper<>(
                        rs.getString(COLUMN_EXTERNAL_REFERENCE),
                        rs.getString(COLUMN_OBJECT_TYPE),
                        map
                    ));
                }
                return result;
            }
        );
    }
}
