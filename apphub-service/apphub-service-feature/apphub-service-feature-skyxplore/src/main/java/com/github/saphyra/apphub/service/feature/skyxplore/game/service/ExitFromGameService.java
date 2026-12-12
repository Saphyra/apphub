package com.github.saphyra.apphub.service.feature.skyxplore.game.service;

import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.service.GamePlayerDisconnectedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class ExitFromGameService {
    private final SkyXploreGameMainWebSocketHandler webSocketHandler;
    private final GamePlayerDisconnectedService gamePlayerDisconnectedService;
    private final GameCache gameCache;

    public void exitFromGame(UUID userId) {
        gamePlayerDisconnectedService.playerDisconnected(userId, webSocketHandler);
        gameCache.findByUserId(userId)
            .ifPresent(gameCache::delete); //Removal is necessary to let the user logging in to another game instantly
    }
}
