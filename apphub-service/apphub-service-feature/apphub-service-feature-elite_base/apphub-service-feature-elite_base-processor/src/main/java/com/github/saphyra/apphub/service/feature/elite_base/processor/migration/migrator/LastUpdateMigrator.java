package com.github.saphyra.apphub.service.feature.elite_base.processor.migration.migrator;

import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.common_domain.TriWrapper;
import com.github.saphyra.apphub.lib.common_util.collection.CollectionUtils;
import com.github.saphyra.apphub.lib.error_report.ErrorReporterService;
import com.github.saphyra.apphub.lib.sql_builder.SqlBuilder;
import com.github.saphyra.apphub.lib.sql_builder.table.QualifiedTable;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.ObjectType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.last_update.LastUpdatePartitionCreator;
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

import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_EXTERNAL_REFERENCE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_LAST_UPDATE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_OBJECT_TYPE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_LAST_UPDATE_V2;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_LAST_UPDATE_V3;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.migration.MigratorConstants.MAX_BATCH_SIZE;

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

    @PostConstruct
    void migrate() {
        log.info("Migrating LastUpdate to V3...");

        int totalCount = 0;
        List<TriWrapper<String, String, Map<String, Object>>> batch;
        do {
            batch = fetchBatch();
            totalCount += batch.size();

            save(batch);
            delete(batch);
            log.info("Processed batch of size {}. Total: {}", batch.size(), totalCount);
        } while (!batch.isEmpty());

        log.info("{} records are migrated to LastUpdate V3", totalCount);
    }

    private void delete(List<TriWrapper<String, String, Map<String, Object>>> batch) {
        String sql = "DELETE FROM %s.%s WHERE %s = :%s AND %s = %s".formatted(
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
            .limit(MAX_BATCH_SIZE)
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
