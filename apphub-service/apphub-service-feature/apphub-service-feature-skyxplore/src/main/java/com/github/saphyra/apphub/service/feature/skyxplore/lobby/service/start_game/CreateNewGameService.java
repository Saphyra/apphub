package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.api.feature.skyxplore.server.game.platform.SkyXploreGameCreationController;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyAlliance;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
class CreateNewGameService {
    private final SkyXploreLobbyWebSocketHandler skyXploreLobbyWebSocketHandler;
    private final SkyXploreGameCreationController createNewGameService;
    private final AllianceSetupValidator allianceSetupValidator;

    void createNewGame(Lobby lobby) {
        Map<UUID, UUID> players = new HashMap<>();
        lobby.getPlayers()
            .values()
            .forEach(player -> players.put(player.getUserId(), player.getAllianceId()));

        Map<UUID, String> alliances = lobby.getAlliances()
            .stream()
            .collect(Collectors.toMap(LobbyAlliance::getAllianceId, LobbyAlliance::getAllianceName));

        SkyXploreGameCreationRequest request = SkyXploreGameCreationRequest.builder()
            .host(lobby.getHost())
            .players(players)
            .alliances(alliances)
            .settings(lobby.getSettings())
            .gameName(lobby.getLobbyName())
            .ais(lobby.getAis())
            .build();

        allianceSetupValidator.check(request);

        UUID gameId = createNewGameService.createGame(request);
        lobby.setGameCreationStarted(true);
        lobby.setGameId(gameId);

        WebSocketEvent event = WebSocketEvent.builder()
            .eventName(WebSocketEventName.SKYXPLORE_LOBBY_GAME_CREATION_INITIATED)
            .build();

        skyXploreLobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), event);
    }
}
