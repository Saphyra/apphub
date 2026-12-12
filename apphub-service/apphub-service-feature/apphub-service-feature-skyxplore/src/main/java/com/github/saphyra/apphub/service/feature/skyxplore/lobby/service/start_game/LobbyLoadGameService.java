package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreLoadGameRequest;
import com.github.saphyra.apphub.api.feature.skyxplore.server.game.platform.SkyXploreGameCreationController;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@RequiredArgsConstructor
@Slf4j
class LobbyLoadGameService {
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;
    private final SkyXploreGameCreationController gameCreationController;

    void loadGame(Lobby lobby) {
        SkyXploreLoadGameRequest request = SkyXploreLoadGameRequest.builder()
            .host(lobby.getHost())
            .gameId(lobby.getGameId())
            .players(new ArrayList<>(lobby.getPlayers().keySet()))
            .build();

        gameCreationController.loadGame(request);
        lobby.setGameCreationStarted(true);

        WebSocketEvent event = WebSocketEvent.builder()
            .eventName(WebSocketEventName.SKYXPLORE_LOBBY_GAME_CREATION_INITIATED)
            .build();

        lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), event);
    }
}
