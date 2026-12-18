package com.github.saphyra.apphub.service.feature.skyxplore.common;

import com.github.saphyra.apphub.api.feature.skyxplore.GenericSkyXploreEndpoints;
import com.github.saphyra.apphub.lib.common_domain.DeleteByUserIdDao;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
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
    private final PlayerDao playerDao;
    private final GameDao gameDao;

    @Override
    @Transactional
    public void deleteAccount(UUID userId) {
        playerDao.getByUserId(userId)
            .forEach(this::deleteForPlayer);

        deleteByUserIdDaos.forEach(deleteByUserIdDao -> deleteByUserIdDao.deleteByUserId(userId));
    }

    private void deleteForPlayer(Player player) {
        UUID gameId = player.getGameId();
        UUID userId = player.getUserId();
        GameDto gameDto = gameDao.findByIdValidated(gameId);

        if (gameDto.getHost().equals(userId)) {
            log.info("{} is the host. Deleting game {}", userId, gameId);

            gameCache.findById(gameId)
                .ifPresent(game -> {
                    webSocketHandler.sendEvent(game.getConnectedPlayers(), WebSocketEventName.REDIRECT, GenericSkyXploreEndpoints.SKYXPLORE_MAIN_MENU_PAGE);
                    gameCache.delete(game);
                });
        } else {
            log.info("Setting player {} to ai", userId);
            player.setAi(true);
            player.setConnected(true);
            player.setPlayerName(player.getPlayerName() + " (AI)");
            playerDao.save(player);
        }
    }
}
