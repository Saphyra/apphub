package com.github.saphyra.apphub.ci.tool;

import com.github.saphyra.apphub.ci.value.PlatformProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;

import java.net.URI;

@Component
@RequiredArgsConstructor
public class DynamoDbConnector {
    private static final String DUMMY_ACCESS_KEY_ID = "dummyaccesskeyid";
    private static final String DUMMY_SECRET_KEY = "dummysecretkey";
    private static final String DYNAM_DB_URL_TEMPLATE = "http://localhost:%s";

    private final PlatformProperties platformProperties;

    public DynamoDbClient dummyClient() {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(DUMMY_ACCESS_KEY_ID, DUMMY_SECRET_KEY);

        DynamoDbClientBuilder builder = DynamoDbClient.builder()
            .region(Region.EU_CENTRAL_1)
            .credentialsProvider(StaticCredentialsProvider.create(credentials));

        builder = builder.endpointOverride(URI.create(DYNAM_DB_URL_TEMPLATE.formatted(platformProperties.getLocalDynamoDbPort())));

        return builder.build();
    }
}
