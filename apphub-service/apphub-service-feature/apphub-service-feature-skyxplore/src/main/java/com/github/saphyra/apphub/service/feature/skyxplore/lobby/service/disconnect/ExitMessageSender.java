package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.disconnect;

import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class ExitMessageSender {
    private final CharacterDao characterDao;
    private final DateTimeUtil dateTimeUtil;
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    void sendExitMessage(UUID userId, Lobby lobby, boolean onlyInvited) {
        ExitMessage payload = ExitMessage.builder()
            .userId(userId)
            .host(lobby.getHost().equals(userId))
            .characterName(characterDao.findByIdValidated(userId).getName())
            .expectedPlayer(lobby.getExpectedPlayers().contains(userId))
            .createdAt(dateTimeUtil.getCurrentTimeEpochMillis())
            .onlyInvited(onlyInvited)
            .build();
        lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_EXIT, payload);
    }
}
