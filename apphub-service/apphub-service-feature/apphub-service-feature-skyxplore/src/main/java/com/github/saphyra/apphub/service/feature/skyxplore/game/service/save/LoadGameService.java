package com.github.saphyra.apphub.service.feature.skyxplore.game.service.save;

import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBean;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSave;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory.GameFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game.GameLoadedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class LoadGameService {
    private final GameCache gameCache;
    private final ExecutorServiceBean executorServiceBean;
    private final GameLoadedService gameLoadedService;
    private final GameDao gameDao;
    private final AccessTokenProvider accessTokenProvider;
    private final GameFactory gameFactory;
    private final GameSaveDao gameSaveDao;

    public void loadGame(UUID userId, UUID gameId, UUID gameSaveId) {
        GameDto game = gameDao.findByIdValidated(gameId);

        if (!game.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " must not load game " + gameId);
        }

        GameSave gameSave = gameSaveDao.findByGameIdAndGameSaveIdValidated(gameId, gameSaveId);

        executorServiceBean.execute(() -> loadGame(game, gameSave.getStoredFileId()));
    }

    private void loadGame(GameDto gameDto, UUID storedFileId) {
        try (var _ = accessTokenProvider.set(gameDto.getHost())) {

            Game game = gameFactory.create(gameDto, storedFileId);
            gameCache.put(game);

            gameLoadedService.gameLoaded(gameDto.getGameId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
