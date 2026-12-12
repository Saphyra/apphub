package com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby;

import com.github.saphyra.apphub.api.feature.skyxplore.GenericSkyXploreEndpoints;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.lib.web_socket.core.handler.AbstractWebSocketHandler;
import com.github.saphyra.apphub.lib.web_socket.core.handler.WebSocketHandlerContext;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.handler.WebSocketEventHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.JoinToLobbyService;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.disconnect.LobbyPlayerDisconnectedService;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class SkyXploreLobbyWebSocketHandler extends AbstractWebSocketHandler {
    private final List<WebSocketEventHandler> eventHandlers;
    private final ApplicationContextProxy applicationContextProxy;

    @Builder
    public SkyXploreLobbyWebSocketHandler(
        WebSocketHandlerContext context,
        List<WebSocketEventHandler> eventHandlers,
        ApplicationContextProxy applicationContextProxy
    ) {
        super(context);
        this.eventHandlers = eventHandlers;
        this.applicationContextProxy = applicationContextProxy;
    }

    @Override
    public String getEndpoint() {
        return GenericSkyXploreEndpoints.WS_CONNECTION_SKYXPLORE_LOBBY;
    }

    @Override
    protected void afterConnection(UUID userId, String sessionId) {
        log.info("{} is joined to lobby", userId);
        applicationContextProxy.getBean(JoinToLobbyService.class)
            .userJoinedToLobby(userId);
    }

    @Override
    protected void afterDisconnection(UUID userId, String sessionId) {
        log.info("{} is disconnected from lobby", userId);
        applicationContextProxy.getBean(LobbyPlayerDisconnectedService.class)
            .playerDisconnected(userId);
    }

    @Override
    protected void handleMessage(UUID userId, WebSocketEvent event, String sessionId) {
        eventHandlers.stream()
            .filter(webSocketEventHandler -> webSocketEventHandler.canHandle(event.getEventName()))
            .forEach(webSocketEventHandler -> webSocketEventHandler.handle(userId, event, this));
    }
}
