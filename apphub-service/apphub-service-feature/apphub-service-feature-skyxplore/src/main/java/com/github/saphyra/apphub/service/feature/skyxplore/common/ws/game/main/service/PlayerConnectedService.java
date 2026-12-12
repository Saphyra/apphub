package com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.service;

import com.github.saphyra.apphub.lib.common_domain.OneParamResponse;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.chat.SystemMessage;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.player.Player;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlayerConnectedService {
    private final GameCache gameCache;
    private final CharacterDao characterDao;

    public void playerConnected(UUID userId, SkyXploreGameMainWebSocketHandler webSocketHandler) {
        Game game = gameCache.findByUserIdValidated(userId);

        Player player = game.getPlayers()
            .get(userId);
        boolean isPlayerDisconnected = !isNull(player.getDisconnectedAt());

        player.setConnected(true);
        player.setDisconnectedAt(null);

        webSocketHandler.sendEvent(userId, WebSocketEventName.SKYXPLORE_GAME_PAUSED, game.isGamePaused());

        String characterName = characterDao.findByIdValidated(userId)
            .getName();

        game.getChat()
            .getRooms()
            .stream()
            .filter(chatRoom -> chatRoom.getMembers().contains(userId))
            .forEach(chatRoom -> webSocketHandler.sendEvent(
                game.filterConnectedPlayersFrom(chatRoom.getMembers()),
                WebSocketEventName.SKYXPLORE_GAME_USER_JOINED,
                new SystemMessage(chatRoom.getId(), characterName, userId))
            );

        game.setExpiresAt(null);

        if (isPlayerDisconnected) {
            webSocketHandler.sendEvent(game.getHost(), WebSocketEventName.SKYXPLORE_GAME_PLAYER_RECONNECTED, new OneParamResponse<>(player.getPlayerName()));
        }
    }
}
