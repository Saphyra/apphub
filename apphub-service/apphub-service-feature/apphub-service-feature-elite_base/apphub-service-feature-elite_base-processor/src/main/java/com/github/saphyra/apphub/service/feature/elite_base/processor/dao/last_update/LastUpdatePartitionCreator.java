package com.github.saphyra.apphub.service.feature.elite_base.processor.dao.last_update;

import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.ObjectType;
import jakarta.annotation.PostConstruct;
import liquibase.integration.spring.SpringLiquibase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_EXTERNAL_REFERENCE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.SCHEMA;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_LAST_UPDATE_V3;
import static java.util.Objects.nonNull;

@Component
@RequiredArgsConstructor
@Profile("!test")
@Slf4j
public class LastUpdatePartitionCreator {
    //Ensure migration runs after liquibase is finished
    @SuppressWarnings("unused")
    private final SpringLiquibase liquibase;
    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    void createTables() {
        List<ObjectType> objectTypes = Arrays.stream(ObjectType.values())
            .filter(objectType -> !ObjectType.DEPRECATED_OBJECT_TYPES.contains(objectType))
            .toList();
        log.info("Creating partition tables for ObjectTypes {} for table {}", objectTypes, TABLE_LAST_UPDATE_V3);

        objectTypes.forEach(this::createTable);

        log.info("Partition creation finished for table {}", TABLE_LAST_UPDATE_V3);
    }

    private void createTable(ObjectType objectType) {
        String partitionName = TABLE_LAST_UPDATE_V3 + "_" + objectType.name().toLowerCase();
        log.info("Starting partition creation process for ObjectType {}", objectType);

        if (!partitionExists(partitionName)) {
            log.info("Creating partition table for ObjectType {}", objectType);
            createPartition(objectType, partitionName);
            log.info("Partition table for ObjectType {} created successfully", objectType);
        } else {
            log.info("Partition table for ObjectType {} already exists", objectType);
        }

        log.info("Partition creation process finished for ObjectType {}", objectType);
    }

    private void createPartition(ObjectType objectType, String partitionName) {
        if (objectType.getPartitionSize() == 1) {
            createSimplePartition(objectType, partitionName);
        } else {
            createPartitionedPartition(objectType, partitionName);
        }

        if (nonNull(objectType.getReferencedTable()) && nonNull(objectType.getReferencedColumn())) {
            addForeignKeyConstraint(objectType, partitionName);
        }
    }

    private void createPartitionedPartition(ObjectType objectType, String partitionName) {
        log.info("Creating partitioned partition table {} for ObjectType {}", partitionName, objectType);

        String createPartitionSql = """
                CREATE TABLE ${schema}.${partitionName}
                PARTITION OF ${schema}.${parentName}
                FOR VALUES IN ('${value}')
                PARTITION BY HASH (${columnName});
            """
            .replace("${schema}", SCHEMA)
            .replace("${partitionName}", partitionName)
            .replace("${parentName}", TABLE_LAST_UPDATE_V3)
            .replace("${value}", objectType.name())
            .replace("${columnName}", COLUMN_EXTERNAL_REFERENCE);

        log.info("Executing SQL {}", createPartitionSql);
        jdbcTemplate.update(createPartitionSql);

        createSubpartitions(objectType, partitionName);
        log.info("Partitioned partition table {} for ObjectType {} created successfully", partitionName, objectType);
    }

    private void createSubpartitions(ObjectType objectType, String partitionName) {
        for (int i = 0; i < objectType.getPartitionSize(); i++) {
            log.info("Creating subpartition {} for partitioned partition table {} for ObjectType {}", i, partitionName, objectType);

            String subPartitionName = partitionName + "_" + i;
            String createSubPartitionSql = """
                    CREATE TABLE ${schema}.${subPartitionName}
                    PARTITION OF ${schema}.${parentPartitionName}
                    FOR VALUES WITH (MODULUS ${modulus}, REMAINDER ${remainder});
                """
                .replace("${schema}", SCHEMA)
                .replace("${subPartitionName}", subPartitionName)
                .replace("${parentPartitionName}", partitionName)
                .replace("${modulus}", String.valueOf(objectType.getPartitionSize()))
                .replace("${remainder}", String.valueOf(i));

            log.info("Executing SQL {}", createSubPartitionSql);
            jdbcTemplate.update(createSubPartitionSql);
            log.info("Subpartition {} for partitioned partition table {} for ObjectType {} created successfully", i, partitionName, objectType);
        }
    }

    private void addForeignKeyConstraint(ObjectType objectType, String partitionName) {
        log.info("Adding foreign key constraint for partition table {} referencing {}.{}", partitionName, objectType.getReferencedTable(), objectType.getReferencedColumn());
        String constraintName = partitionName + "_" + COLUMN_EXTERNAL_REFERENCE + "_fk";
        String sql = """
                ALTER TABLE ${schema}.${partitionName}
                ADD CONSTRAINT ${constraintName}
                FOREIGN KEY (${columnName})
                REFERENCES ${schema}.${referencedTable}(${referencedColumn});
            """
            .replace("${schema}", SCHEMA)
            .replace("${partitionName}", partitionName)
            .replace("${constraintName}", constraintName)
            .replace("${columnName}", COLUMN_EXTERNAL_REFERENCE)
            .replace("${referencedTable}", objectType.getReferencedTable())
            .replace("${referencedColumn}", objectType.getReferencedColumn());

        log.info("Executing SQL {}", sql);
        jdbcTemplate.update(sql);
        log.info("Foreign key constraint for partition table {} added successfully", partitionName);
    }

    private void createSimplePartition(ObjectType objectType, String partitionName) {
        log.info("Creating simple partition table {} for ObjectType {}", partitionName, objectType);
        String sql = """
                CREATE TABLE ${schema}.${partitionName}
                PARTITION OF ${schema}.${parentName}
                FOR VALUES IN ('${value}');
            """
            .replace("${schema}", SCHEMA)
            .replace("${partitionName}", partitionName)
            .replace("${parentName}", TABLE_LAST_UPDATE_V3)
            .replace("${value}", objectType.name());

        log.info("Executing SQL {}", sql);
        jdbcTemplate.update(sql);
    }

    //Check if partition table exists
    private boolean partitionExists(String partitionName) {
        String sql = "SELECT to_regclass('%s.%s')".formatted(SCHEMA, partitionName);
        String result = jdbcTemplate.queryForObject(sql, String.class);

        return nonNull(result);
    }
}
