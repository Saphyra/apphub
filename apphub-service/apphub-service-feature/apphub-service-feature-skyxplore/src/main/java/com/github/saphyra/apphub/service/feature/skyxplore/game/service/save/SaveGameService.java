package com.github.saphyra.apphub.service.feature.skyxplore.game.service.save;

import com.github.saphyra.apphub.api.platform.storage.client.StorageClient;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.AllianceDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSave;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SaveGameService {
    private final GameCache gameCache;
    private final GameSaveFactory gameSaveFactory;
    private final GameSaveDao gameSaveDao;
    private final StorageClient storageClient;
    private final AccessTokenProvider accessTokenProvider;
    private final GameDao gameDao;
    private final GameConverter gameConverter;
    private final PlayerDao playerDao;
    private final AllianceDao allianceDao;
    private final GameDataSerializer gameDataSerializer;

    public void save(UUID userId) {
        Game game = gameCache.findByUserIdValidated(userId);

        if (!game.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " is not a host of game " + game.getGameId());
        }

        game.getEventLoop()
            .processWithWait(() -> {
                try (var _ = accessTokenProvider.set(game.getHost())) {
                    saveData(game);
                } catch (Exception e) {
                    throw new RuntimeException(e);

                }
            })
            .getOrThrow();
    }

    public void saveNew(Game game) {
        try (var _ = accessTokenProvider.set(game.getHost())) {
            saveData(game);

            GameDto gameDto = gameConverter.toDto(game);
            gameDao.save(gameDto);

            playerDao.saveAll(game.getPlayers().values());
            allianceDao.saveAll(game.getData().getAlliances().values());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void saveData(Game game) {
        byte[] bytes = gameDataSerializer.serialize(game.getData());
        GameSave save = gameSaveFactory.create(game.getHost(), game.getGameId(), game.getGameName(), bytes.length);

        Resource file = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return "save.json";
            }
        };

        storageClient.uploadFile(save.getStoredFileId(), file, accessTokenProvider.getAsString());
        gameSaveDao.save(save);
    }
}
