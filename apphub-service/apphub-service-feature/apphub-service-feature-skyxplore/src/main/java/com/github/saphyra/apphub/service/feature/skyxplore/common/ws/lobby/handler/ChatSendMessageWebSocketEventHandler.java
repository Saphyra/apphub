package com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.handler;

import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.ValidationUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.utils.LobbyConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChatSendMessageWebSocketEventHandler implements WebSocketEventHandler {
    private final LobbyDao lobbyDao;
    private final CharacterDao characterDao;
    private final DateTimeUtil dateTimeUtil;

    @Override
    public boolean canHandle(WebSocketEventName eventName) {
        return WebSocketEventName.SKYXPLORE_LOBBY_CHAT_SEND_MESSAGE == eventName;
    }

    @Override
    public void handle(UUID from, WebSocketEvent event, SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler) {
        log.info("Sending message from {}", from);
        String messageText = event.getPayload().toString();
        ValidationUtil.maxLength(messageText, LobbyConstants.MAX_CHAT_MESSAGE_LENGTH, "message");

        Lobby lobby = lobbyDao.findByUserIdValidated(from);

        String senderName = characterDao.findByIdValidated(from)
            .getName();

        Message message = Message.builder()
            .senderId(from)
            .senderName(senderName)
            .message(messageText)
            .createdAt(dateTimeUtil.getCurrentTimeEpochMillis())
            .build();

        lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_CHAT_SEND_MESSAGE, message);
    }

    @Data
    @AllArgsConstructor
    @Builder
    public static class Message {
        private UUID senderId;
        private String senderName;
        private String message;
        private Long createdAt;
    }
}
