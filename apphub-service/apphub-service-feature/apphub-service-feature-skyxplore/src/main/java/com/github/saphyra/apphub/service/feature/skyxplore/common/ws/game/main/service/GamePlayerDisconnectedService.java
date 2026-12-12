package com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.service;

import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.config.SkyXploreProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.chat.SystemMessage;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.player.Player;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class GamePlayerDisconnectedService {
    private final GameCache gameCache;
    private final CharacterDao characterDao;
    private final DateTimeUtil dateTimeUtil;
    private final SkyXploreProperties configuration;

    public void playerDisconnected(UUID userId, SkyXploreGameMainWebSocketHandler webSocketHandler) {
        gameCache.findByUserId(userId).ifPresent(game -> {
            Player player = game.getPlayers()
                .get(userId);
            player.setConnected(false);
            player.setDisconnectedAt(dateTimeUtil.getCurrentDateTime());

            if (game.getConnectedPlayers().isEmpty()) {
                game.setExpiresAt(dateTimeUtil.getCurrentDateTime().plusSeconds(configuration.getAbandonedGameExpirationSeconds()));
                return;
            }

            String characterName = characterDao.findByIdValidated(userId)
                .getName();

            game.getChat()
                .getRooms()
                .stream()
                .filter(chatRoom -> chatRoom.getMembers().contains(userId))
                .forEach(chatRoom -> webSocketHandler.sendEvent(
                    game.filterConnectedPlayersFrom(chatRoom.getMembers()),
                    WebSocketEventName.SKYXPLORE_GAME_USER_LEFT,
                    new SystemMessage(chatRoom.getId(), characterName, userId))
                );
        });
    }
}
