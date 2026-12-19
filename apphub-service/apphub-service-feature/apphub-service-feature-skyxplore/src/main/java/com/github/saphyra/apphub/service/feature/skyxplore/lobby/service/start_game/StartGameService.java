package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerStatus;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class StartGameService {
    private final LobbyDao lobbyDao;
    private final CreateNewGameService createNewGameService;
    private final LobbyLoadGameService lobbyLoadGameService;

    public void startGame(UUID userId) {
        Lobby lobby = lobbyDao.findByUserIdValidated(userId);

        if (!lobby.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " must not start the game.");
        }

        boolean allReady = lobby.getPlayers()
            .values()
            .stream()
            .allMatch(player -> player.getStatus().equals(LobbyPlayerStatus.READY));
        if (!allReady) {
            throw ExceptionFactory.notLoggedException(HttpStatus.PRECONDITION_FAILED, ErrorCode.LOBBY_PLAYER_NOT_READY, "There are member(s) not ready.");
        }

        switch (lobby.getType()) {
            case NEW_GAME -> createNewGameService.createNewGame(lobby);
            case LOAD_GAME -> lobbyLoadGameService.loadGame(lobby);
            default -> throw ExceptionFactory.reportedException(HttpStatus.NOT_IMPLEMENTED, "Unhandled lobbyType: " + lobby.getType());
        }
    }
}
