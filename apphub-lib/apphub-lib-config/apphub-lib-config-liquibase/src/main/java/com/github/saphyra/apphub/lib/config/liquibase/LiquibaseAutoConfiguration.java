package com.github.saphyra.apphub.lib.config.liquibase;

import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBean;
import com.github.saphyra.apphub.lib.monitoring.core.MetricRegistry;
import liquibase.integration.spring.SpringLiquibase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.repository.CrudRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static java.util.Objects.isNull;

@AutoConfiguration
@Slf4j
public class LiquibaseAutoConfiguration {
    private static final String CREATE_SCHEMA_SQL = "create schema if not exists %s";

    @Bean
    SpringLiquibase liquibase(
        DataSource dataSource,
        @Value("${liquibase.changelog.location:classpath:database/changelog-master.xml}") String changeLogLocation,
        @Value("${liquibase.schema:test}") String schema
    ) {
        log.debug("ChangeLogLocation: {}", changeLogLocation);
        createSchema(dataSource, schema);
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setChangeLog(changeLogLocation);
        liquibase.setDataSource(dataSource);
        liquibase.setLiquibaseSchema(schema);
        return liquibase;
    }

    @Bean
    TableSizeMonitoringReporter tableSizeMonitoringReporter(MetricRegistry metricRegistry, List<CrudRepository<?, ?>> repositories, ExecutorServiceBean executorServiceBean) {
        return new TableSizeMonitoringReporter(metricRegistry, executorServiceBean, repositories);
    }

    private void createSchema(DataSource dataSource, String schema) {
        Connection connection = null;
        Statement statement = null;

        try {
            connection = dataSource.getConnection();

            statement = connection.createStatement();
            statement.execute(String.format(CREATE_SCHEMA_SQL, schema));
        } catch (SQLException e) {
            throw new RuntimeException("Schema creation failed.", e);
        } finally {
            try {
                if (!isNull(statement)) {
                    statement.close();
                }
                if (!isNull(connection)) {
                    connection.close();
                }
            } catch (SQLException exception) {
                log.warn("Failed closing connection", exception);
            }
        }
    }
}
