package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game;

import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.LoadGameService;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
class LobbyLoadGameService {
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;
    private final LoadGameService loadGameService;

    void loadGame(Lobby lobby) {
        loadGameService.loadGame(lobby.getHost(), lobby.getGameId(), lobby.getGameSaveId());
        lobby.setGameCreationStarted(true);

        WebSocketEvent event = WebSocketEvent.builder()
            .eventName(WebSocketEventName.SKYXPLORE_LOBBY_GAME_CREATION_INITIATED)
            .build();

        lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), event);
    }
}
