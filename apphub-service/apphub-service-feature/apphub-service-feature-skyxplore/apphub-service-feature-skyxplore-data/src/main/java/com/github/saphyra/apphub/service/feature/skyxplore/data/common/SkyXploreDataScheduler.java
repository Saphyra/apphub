package com.github.saphyra.apphub.service.feature.skyxplore.data.common;

import com.github.saphyra.apphub.service.feature.skyxplore.data.save_game.GameCleanupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
class SkyXploreDataScheduler {
    private final GameCleanupService gameCleanupService;

    @Scheduled(fixedRateString = "${game.deletion.interval}")
    void deleteGamesMarkedForDeletion() {
        log.info("Deleting games marked for deletion...");
        gameCleanupService.deleteMarkedGames();
    }
}
