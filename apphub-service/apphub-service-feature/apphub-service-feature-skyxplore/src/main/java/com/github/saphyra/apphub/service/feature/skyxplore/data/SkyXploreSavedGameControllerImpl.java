package com.github.saphyra.apphub.service.feature.skyxplore.data;

import com.github.saphyra.apphub.api.feature.skyxplore.response.GameSaveResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.SavedGameResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.server.data.SkyXploreSavedGameController;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveDeletionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@Slf4j
@RequiredArgsConstructor
public class SkyXploreSavedGameControllerImpl implements SkyXploreSavedGameController {
    private final GameDeletionService gameDeletionService;
    private final SavedGameQueryService savedGameQueryService;
    private final GameSaveDao gameSaveDao;
    private final GameDao gameDao;
    private final GameSaveDeletionService gameSaveDeletionService;

    @Override
    public List<SavedGameResponse> getSavedGames(AccessToken accessToken) {
        log.info("Querying saved games for {}", accessToken.getUserId());
        return savedGameQueryService.getSavedGames(accessToken.getUserId());
    }

    @Override
    public void deleteGame(UUID gameId, AccessToken accessToken) {
        log.info("{} wants to delete game {}", accessToken.getUserId(), gameId);
        gameDeletionService.deleteByGameId(gameId, accessToken.getUserId());
    }

    @Override
    public List<GameSaveResponse> getGameSaves(UUID gameId, AccessToken accessToken) {
        log.info("{} wants to get saves for game {}", accessToken.getUserId(), gameId);

        GameDto game = gameDao.findByIdValidated(gameId);
        if(!game.getHost().equals(accessToken.getUserId())){
            throw ExceptionFactory.forbiddenOperation("User " + accessToken.getUserId() + " is not host of game " + gameId);
        }

        return gameSaveDao.getByGameId(gameId)
            .stream()
            .map(gameSave ->  GameSaveResponse.builder()
                .gameSaveId(gameSave.getGameSaveId())
                .gameId(gameSave.getGameId())
                .savedAt(gameSave.getSavedAt())
                .build())
            .toList();
    }

    @Override
    public void deleteGameSave(UUID gameId, UUID gameSaveId, AccessToken accessToken) {
        log.info("{} wants to delete save {} for game {}", accessToken.getUserId(), gameSaveId, gameId);

        GameDto game = gameDao.findByIdValidated(gameId);
        if(!game.getHost().equals(accessToken.getUserId())){
            throw ExceptionFactory.forbiddenOperation("User " + accessToken.getUserId() + " is not host of game " + gameId);
        }

        gameSaveDeletionService.delete(gameId, gameSaveId);
    }
}
