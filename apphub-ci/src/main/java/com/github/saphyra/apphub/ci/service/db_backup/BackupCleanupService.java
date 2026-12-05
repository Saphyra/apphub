package com.github.saphyra.apphub.ci.service.db_backup;

import com.github.saphyra.apphub.ci.api.model.TreeNode;
import com.github.saphyra.apphub.ci.util.DateTimeUtil;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
class BackupCleanupService {
    private final S3ListService s3ListService;
    private final DateTimeUtil dateTimeUtil;
    private final ObjectMapper objectMapper;

    List<TreeNode> getOldBackups(String s3AccessKey, String s3SecretKey, String s3Bucket, LocalDateTime expiration) {
        List<BackupInfo> expiredTables = getExpiredTables(s3AccessKey, s3SecretKey, s3Bucket, expiration);

        // Group expired tables hierarchically by database, version, backedUp timestamp, and table name
        var grouped = expiredTables.stream()
            .collect(Collectors.groupingBy(b -> b.database,
                Collectors.groupingBy(b -> b.version,
                    Collectors.groupingBy(b -> b.backedUp,
                        Collectors.mapping(b -> b.tableName, Collectors.toList())))));

        List<TreeNode> result = new ArrayList<>();
        for (var dbEntry : grouped.entrySet()) {
            String database = dbEntry.getKey();
            var versionMap = dbEntry.getValue();
            TreeNode dbNode = new TreeNode(database, new ArrayList<>());

            for (var verEntry : versionMap.entrySet()) {
                String version = verEntry.getKey();
                var backupMap = verEntry.getValue();
                TreeNode verNode = new TreeNode(version, new ArrayList<>());

                for (var backupEntry : backupMap.entrySet()) {
                    LocalDateTime backedUp = backupEntry.getKey();
                    String dateStr = dateTimeUtil.format(backedUp); // format timestamp as string
                    var tables = backupEntry.getValue();
                    TreeNode backupNode = new TreeNode(dateStr, new ArrayList<>());

                    for (String table : tables) {
                        TreeNode tableNode = new TreeNode(table, new ArrayList<>());
                        backupNode.getChildren().add(tableNode);
                    }
                    verNode.getChildren().add(backupNode);
                }
                dbNode.getChildren().add(verNode);
            }
            result.add(dbNode);
        }

        log.info("Result: {}", objectMapper.writeValueAsString(result));
        return result;
    }

    public void cleanup(String s3AccessKey, String s3SecretKey, String s3Bucket, LocalDateTime expiration) {
        List<String> toDelete = getExpiredTables(s3AccessKey, s3SecretKey, s3Bucket, expiration)
            .stream()
            .map(backupInfo -> backupInfo.fileName)
            .toList();

        log.info("Deleting backup files: {}", objectMapper.writeValueAsString(toDelete));

        try (S3Client client = DbBackupUtil.createS3Client(s3AccessKey, s3SecretKey)) {
            Lists.partition(toDelete, 1000)
                .forEach(batch -> {
                    List<ObjectIdentifier> objectIdentifiers = batch.stream()
                        .map(fileName -> ObjectIdentifier.builder().key(fileName).build())
                        .toList();

                    Delete delete = Delete.builder()
                        .objects(objectIdentifiers)
                        .build();

                    DeleteObjectsRequest request = DeleteObjectsRequest.builder()
                        .bucket(s3Bucket)
                        .delete(delete)
                        .build();

                    client.deleteObjects(request);
                });
        } catch (Exception e) {
            log.error("Error during cleanup", e);
            throw e;
        }
    }

    private List<BackupInfo> getExpiredTables(String s3AccessKey, String s3SecretKey, String s3Bucket, LocalDateTime expiration) {
        return s3ListService.readBucket(s3AccessKey, s3SecretKey, s3Bucket)
            .stream()
            .map(path -> {
                String[] parts = path.split("/");
                if (parts.length < 4) {
                    log.warn("Invalid path: {}", path);
                    return null;
                }
                String database = parts[0];
                String version = parts[1];
                LocalDateTime backedUp = dateTimeUtil.parse(parts[2]);
                String tableName = parts[3].replace(".bin.gz", "");
                return new BackupInfo(database, version, backedUp, tableName, path);
            })
            .filter(Objects::nonNull)
            .filter(backupInfo -> backupInfo.backedUp.isBefore(expiration))
            .peek(backupInfo -> log.info("Found old backup: {}/{}/{}/{}", backupInfo.database, backupInfo.version, backupInfo.backedUp, backupInfo.tableName))
            .toList();
    }

    private record BackupInfo(String database, String version, LocalDateTime backedUp, String tableName, String fileName) {
    }
}
