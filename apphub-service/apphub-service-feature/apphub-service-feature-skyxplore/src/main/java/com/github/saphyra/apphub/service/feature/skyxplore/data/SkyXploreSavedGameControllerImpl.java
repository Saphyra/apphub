package com.github.saphyra.apphub.service.feature.skyxplore.data;

import com.github.saphyra.apphub.api.feature.skyxplore.response.SavedGameResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.server.data.SkyXploreSavedGameController;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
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
}
