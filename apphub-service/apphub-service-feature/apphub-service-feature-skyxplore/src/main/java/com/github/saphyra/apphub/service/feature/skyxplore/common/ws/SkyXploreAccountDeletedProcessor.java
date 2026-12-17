package com.github.saphyra.apphub.service.feature.skyxplore.common.ws;

import com.github.saphyra.apphub.api.feature.skyxplore.GenericSkyXploreEndpoints;
import com.github.saphyra.apphub.lib.common_domain.DeleteByUserIdDao;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class SkyXploreAccountDeletedProcessor implements AccountDeletedProcessor {
    private final GameCache gameCache;
    private final SkyXploreGameMainWebSocketHandler webSocketHandler;
    private final List<DeleteByUserIdDao> deleteByUserIdDaos;

    @Override
    @Transactional
    public void deleteAccount(UUID userId) {
        gameCache.findByUserId(userId).ifPresent(game -> processUserDeletion(game, userId));
    }

    private void processUserDeletion(Game game, UUID userId) {
        if (game.getHost().equals(userId)) {
            log.info("{} is the host. Deleting game {}", userId, game.getGameId());
            gameCache.delete(game);

            webSocketHandler.sendEvent(game.getConnectedPlayers(), WebSocketEventName.REDIRECT, GenericSkyXploreEndpoints.SKYXPLORE_MAIN_MENU_PAGE);
        } else {
            log.info("Setting player {} to ai", userId);
            Player player = game.getPlayers().get(userId);
            player.setAi(true);
            player.setConnected(true);
            player.setPlayerName(player.getPlayerName() + " (AI)");
        }

        deleteByUserIdDaos.forEach(deleteByUserIdDao -> deleteByUserIdDao.deleteByUserId(userId));
    }
}
