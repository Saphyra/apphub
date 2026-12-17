package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import com.github.saphyra.apphub.api.platform.storage.client.StorageClient;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import com.github.saphyra.apphub.service.feature.skyxplore.common.DeleteByGameIdDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GameSaveDeletionService implements DeleteByGameIdDao {
    private final GameSaveDao gameSaveDao;
    private final StorageClient storageClient;
    private final AccessTokenProvider accessTokenProvider;

    @Override
    public void deleteByGameId(UUID gameId) {
        gameSaveDao.getByGameId(gameId)
            .forEach(this::delete);
    }

    public void delete(UUID gameId, UUID gameSaveId) {
        gameSaveDao.findByGameIdAndGameSaveId(gameId, gameSaveId)
            .ifPresent(this::delete);
    }

    public void delete(GameSave gameSave) {
        storageClient.deleteFile(gameSave.getStoredFileId(), accessTokenProvider.getForUserIdAsString(gameSave.getUserId()));

        gameSaveDao.delete(gameSave);
    }
}
