package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.disconnect;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerStatus;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyPlayer;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.player.LobbyPlayerToResponseConverter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith({MockitoExtension.class})
class GameLobbyPlayerDisconnectedServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();

    @Mock
    private LobbyPlayerToResponseConverter lobbyPlayerToResponseConverter;

    @Mock
    private LobbyDao lobbyDao;

    @Mock
    private SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    @InjectMocks
    private LobbyPlayerDisconnectedService underTest;

    @Mock
    private Lobby lobby;

    @Mock
    private LobbyPlayer player;

    @Mock
    private LobbyPlayerResponse lobbyPlayerResponse;

    @Test
    void playerDisconnected() {
        given(lobbyDao.findByUserId(USER_ID)).willReturn(Optional.of(lobby));
        Map<UUID, LobbyPlayer> players = Map.of(USER_ID, player);
        given(lobby.getPlayers()).willReturn(players);
        given(lobbyPlayerToResponseConverter.convertPlayer(player)).willReturn(lobbyPlayerResponse);

        underTest.playerDisconnected(USER_ID);

        then(player).should().setStatus(LobbyPlayerStatus.DISCONNECTED);
        then(lobbyWebSocketHandler).should().sendEvent(players.keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED, lobbyPlayerResponse);
        then(lobbyWebSocketHandler).should().sendEvent(players.keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_DISCONNECTED, lobbyPlayerResponse);
    }
}