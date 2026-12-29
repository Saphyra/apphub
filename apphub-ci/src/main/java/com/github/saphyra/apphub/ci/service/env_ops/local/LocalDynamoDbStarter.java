package com.github.saphyra.apphub.ci.service.env_ops.local;

import com.github.saphyra.apphub.ci.dao.property.PropertyDao;
import com.github.saphyra.apphub.ci.dao.property.PropertyName;
import com.github.saphyra.apphub.ci.tool.DynamoDbConnector;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.ListTablesRequest;

import java.util.List;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Component
@RequiredArgsConstructor
@Slf4j
class LocalDynamoDbStarter {
    private final PropertyDao propertyDao;
    private final DynamoDbConnector dynamoDbConnector;

    @SneakyThrows
    void startDynamoDb() {
        try (DynamoDbClient client = dynamoDbConnector.dummyClient()) {
            client.listTables(ListTablesRequest.builder().limit(1).build());

            log.info("DynamoDB is already running.");
        } catch (Exception ex) {
            log.info("Starting DynamoDB...");

            String dynamoDbDirectoryLocation = propertyDao.getStringProperty(PropertyName.DYNAMO_DB_LOCAL_DIRECTORY);

            if (isBlank(dynamoDbDirectoryLocation)) {
                throw new IllegalStateException("DynamoDB Directory Location is empty");
            }

            List<String> command = List.of(
                "cmd",
                "/c",
                "start",
                "java",
                "-Djava.library.path=%s/DynamDBLocal_lib".formatted(dynamoDbDirectoryLocation),
                "-jar",
                "%s/DynamoDBLocal.jar".formatted(dynamoDbDirectoryLocation),
                "-sharedDb"
            );

            log.info(String.join(" ", command));

            new ProcessBuilder(command)
                .start();
        }
    }
}
