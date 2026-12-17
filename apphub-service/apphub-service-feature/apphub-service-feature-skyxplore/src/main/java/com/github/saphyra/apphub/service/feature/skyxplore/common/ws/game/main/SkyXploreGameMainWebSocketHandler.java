package com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main;

import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.api.feature.skyxplore.GenericSkyXploreEndpoints;
import com.github.saphyra.apphub.lib.web_socket.core.handler.AbstractWebSocketHandler;
import com.github.saphyra.apphub.lib.web_socket.core.handler.WebSocketHandlerContext;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.handler.WebSocketEventHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.service.PlayerConnectedService;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.service.GamePlayerDisconnectedService;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class SkyXploreGameMainWebSocketHandler extends AbstractWebSocketHandler {
    private final List<WebSocketEventHandler> handlers;
    private final PlayerConnectedService playerConnectedService;
    private final GamePlayerDisconnectedService gamePlayerDisconnectedService;

    @Builder
    SkyXploreGameMainWebSocketHandler(
        WebSocketHandlerContext context,
        List<WebSocketEventHandler> handlers,
        PlayerConnectedService playerConnectedService,
        GamePlayerDisconnectedService gamePlayerDisconnectedService
    ) {
        super(context);
        this.handlers = handlers;
        this.playerConnectedService = playerConnectedService;
        this.gamePlayerDisconnectedService = gamePlayerDisconnectedService;
    }

    @Override
    public String getEndpoint() {
        return GenericSkyXploreEndpoints.WS_CONNECTION_SKYXPLORE_GAME;
    }

    @Override
    protected void handleMessage(UUID userId, WebSocketEvent event, String sessionId) {
        log.debug("Processing WebSocketEvent {} from {}", event.getEventName(), userId);
        List<WebSocketEventHandler> eventHandlers = handlers.stream()
            .filter(webSocketEventHandler -> webSocketEventHandler.canHandle(event.getEventName()))
            .toList();

        eventHandlers.forEach(webSocketEventHandler -> webSocketEventHandler.handle(userId, event, this));

        if (eventHandlers.isEmpty()) {
            log.warn("No {} found for event {}", WebSocketEventHandler.class.getSimpleName(), event.getEventName());
        }
    }

    @Override
    protected void afterConnection(UUID userId, String sessionId) {
        log.info("{} joined to the game.", userId);
        playerConnectedService.playerConnected(userId, this);
    }

    @Override
    public void afterDisconnection(UUID userId, String sessionId) {
        log.info("{} left the game.", userId);
        gamePlayerDisconnectedService.playerDisconnected(userId, this);
    }
}
