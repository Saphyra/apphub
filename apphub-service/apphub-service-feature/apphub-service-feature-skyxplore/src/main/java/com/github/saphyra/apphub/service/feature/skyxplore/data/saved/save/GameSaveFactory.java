package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import com.github.saphyra.apphub.api.platform.storage.client.StorageClient;
import com.github.saphyra.apphub.api.platform.storage.model.CreateFileRequest;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GameSaveFactory {
    private final IdGenerator idGenerator;
    private final DateTimeUtil dateTimeUtil;
    private final StorageClient storageClient;
    private final AccessTokenProvider accessTokenProvider;

    public GameSave create(UUID userId, @NonNull UUID gameId, String gameName, long saveSize) {
        LocalDateTime currentTime = dateTimeUtil.getCurrentDateTime();
        String fileName = gameName + "_" + currentTime.toString() + ".json";

        CreateFileRequest request = CreateFileRequest.builder()
            .fileName(fileName)
            .size(saveSize)
            .build();

        UUID storedFileId = storageClient.createFile(request, accessTokenProvider.getAsString());

        return GameSave.builder()
            .gameSaveId(idGenerator.randomUuid())
            .userId(userId)
            .gameId(gameId)
            .savedAt(currentTime)
            .storedFileId(storedFileId)
            .build();
    }
}
