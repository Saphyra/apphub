package com.github.saphyra.apphub.lib.web_socket.core;

import com.github.saphyra.apphub.lib.web_socket.core.handler.AbstractWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
public class WebSocketScheduler {
    private final List<AbstractWebSocketHandler> webSocketHandlers;

    @Scheduled(fixedRateString = "${interval.webSocket.pingRequest}")
    void sendPing() {
        log.debug("Sending ping to WebSocket connections...");
        webSocketHandlers.forEach(AbstractWebSocketHandler::sendPingRequest);
    }

    @Scheduled(fixedRateString = "${interval.webSocket.connectionCleanup}")
    void connectionCleanup() {
        log.debug("Cleaning up abandoned WebSocket connections...");
        webSocketHandlers.forEach(AbstractWebSocketHandler::cleanUp);
    }
}
