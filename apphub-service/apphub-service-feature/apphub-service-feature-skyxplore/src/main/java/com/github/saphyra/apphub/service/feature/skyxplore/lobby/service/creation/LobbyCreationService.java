package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.creation;

import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.disconnect.ExitFromLobbyService;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.invite.InvitationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class LobbyCreationService {
    private final LobbyNameValidator lobbyNameValidator;
    private final ExitFromLobbyService exitFromLobbyService;
    private final LobbyDao lobbyDao;
    private final LobbyFactory lobbyFactory;
    private final InvitationService invitationService;
    private final GameDao gameDao;
    private final PlayerDao playerDao;
    private final GameSaveDao gameSaveDao;

    public void createNew(UUID userId, String lobbyName) {
        lobbyNameValidator.validate(lobbyName);

        lobbyDao.findByUserId(userId)
            .ifPresent(lobby -> exitFromLobbyService.exit(userId, lobby));

        Lobby lobby = lobbyFactory.createForNewGame(userId, lobbyName);
        lobbyDao.save(lobby);
    }

    public void createForExistingGame(UUID userId, UUID gameId, UUID gameSaveId) {
        lobbyDao.findByUserId(userId)
            .ifPresent(lobby -> exitFromLobbyService.exit(userId, lobby));

        GameDto game = gameDao.findByIdValidated(gameId);

        if (!game.getHost().equals(userId)) {
            throw ExceptionFactory.forbiddenOperation(userId + " has no access to game " + gameId);
        }

        if (game.isMarkedForDeletion()) {
            throw ExceptionFactory.notLoggedException(HttpStatus.LOCKED, ErrorCode.GAME_DELETED, gameId + " is marked for deletion.");
        }

        gameSaveDao.findByGameIdAndGameSaveIdValidated(gameId, gameSaveId); //Verify GameSave exists and belongs to the game.

        List<Player> players = playerDao.getByGameId(gameId);

        Lobby lobby = lobbyFactory.createForLoadGame(
            userId,
            gameId,
            gameSaveId,
            game,
            players
        );

        lobbyDao.save(lobby);

        players.stream()
            .filter(player -> !player.getUserId().equals(userId))
            .filter(player -> !player.isAi())
            .forEach(player -> invitationService.inviteDirectly(userId, player.getUserId(), lobby));
    }
}
