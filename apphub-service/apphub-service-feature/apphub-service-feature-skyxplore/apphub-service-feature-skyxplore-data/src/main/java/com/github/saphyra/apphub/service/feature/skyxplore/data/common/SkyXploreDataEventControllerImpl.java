package com.github.saphyra.apphub.service.feature.skyxplore.data.common;

import com.github.saphyra.apphub.api.feature.skyxplore.data.server.SkyXploreDataEventController;
import com.github.saphyra.apphub.service.feature.skyxplore.data.save_game.GameCleanupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
class SkyXploreDataEventControllerImpl implements SkyXploreDataEventController {
    private final GameCleanupService gameCleanupService;

    @Override
    public void deleteGamesMarkedForDeletion() {
        log.info("Deleting games marked for deletion...");
        gameCleanupService.deleteMarkedGames();
    }
}
