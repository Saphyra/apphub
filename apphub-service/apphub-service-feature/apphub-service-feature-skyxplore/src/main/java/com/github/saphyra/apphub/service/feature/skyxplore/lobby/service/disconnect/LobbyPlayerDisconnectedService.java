package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.disconnect;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerStatus;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyPlayer;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.player.LobbyPlayerToResponseConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class LobbyPlayerDisconnectedService {
    private final LobbyPlayerToResponseConverter lobbyPlayerToResponseConverter;
    private final LobbyDao lobbyDao;
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    public void playerDisconnected(UUID userId) {
        lobbyDao.findByUserId(userId)
            .ifPresent(lobby -> {

                LobbyPlayer lobbyPlayer = lobby.getPlayers()
                    .get(userId);
                lobbyPlayer.setStatus(LobbyPlayerStatus.DISCONNECTED);

                LobbyPlayerResponse response = lobbyPlayerToResponseConverter.convertPlayer(lobbyPlayer);
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED, response);
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_DISCONNECTED, response);
            });
    }
}
