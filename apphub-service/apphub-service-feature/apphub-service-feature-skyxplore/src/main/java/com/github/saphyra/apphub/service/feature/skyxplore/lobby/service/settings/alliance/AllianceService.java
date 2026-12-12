package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.settings.alliance;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.AiPlayer;
import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.AllianceCreatedResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.AllianceResponse;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyAlliance;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyPlayer;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.player.LobbyPlayerToResponseConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AllianceService {
    private static final String NO_ALLIANCE = "no-alliance";
    private static final String NEW_ALLIANCE = "new-alliance";

    private final LobbyDao lobbyDao;
    private final UuidConverter uuidConverter;
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;
    private final LobbyPlayerToResponseConverter lobbyPlayerToResponseConverter;
    private final AllianceToResponseConverter allianceToResponseConverter;
    private final LobbyAllianceFactory lobbyAllianceFactory;

    public List<AllianceResponse> getAlliances(UUID userId) {
        return lobbyDao.findByUserIdValidated(userId)
            .getAlliances()
            .stream()
            .map(allianceToResponseConverter::convertToResponse)
            .collect(Collectors.toList());
    }

    public void setAllianceOfAi(UUID userId, UUID playerId, String allianceValue) {
        Lobby lobby = lobbyDao.findByUserIdValidated(userId);

        if (!lobby.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " must not change the alliance of " + playerId);
        }

        AiPlayer aiPlayer = lobby.getAis()
            .stream()
            .filter(player -> player.getUserId().equals(playerId))
            .findFirst()
            .orElseThrow(() -> ExceptionFactory.notLoggedException(HttpStatus.NOT_FOUND, ErrorCode.DATA_NOT_FOUND, "AiPlayer not found with userId " + playerId));

        switch (allianceValue) {
            case NO_ALLIANCE -> {
                aiPlayer.setAllianceId(null);
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_AI_MODIFIED, aiPlayer);
            }
            case NEW_ALLIANCE -> {
                LobbyAlliance alliance = lobbyAllianceFactory.create(lobby.getAlliances().size());
                lobby.getAlliances()
                    .add(alliance);
                aiPlayer.setAllianceId(alliance.getAllianceId());
                AllianceCreatedResponse allianceCreatedResponse = AllianceCreatedResponse.builder()
                    .alliance(allianceToResponseConverter.convertToResponse(alliance))
                    .ai(aiPlayer)
                    .build();

                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_ALLIANCE_CREATED, allianceCreatedResponse);
            }
            default -> {
                UUID allianceId = uuidConverter.convertEntity(allianceValue);
                aiPlayer.setAllianceId(allianceId);
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_AI_MODIFIED, aiPlayer);
            }
        }
    }

    public void setAllianceOfPlayer(UUID userId, UUID playerId, String allianceValue) {
        Lobby lobby = lobbyDao.findByUserIdValidated(userId);

        if (!lobby.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " must not change the alliance of " + playerId);
        }

        LobbyPlayer lobbyPlayer = lobby.getPlayers()
            .get(playerId);

        switch (allianceValue) {
            case NO_ALLIANCE -> {
                lobbyPlayer.setAllianceId(null);
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED, lobbyPlayerToResponseConverter.convertPlayer(lobbyPlayer));
            }
            case NEW_ALLIANCE -> {
                LobbyAlliance alliance = lobbyAllianceFactory.create(lobby.getAlliances().size());
                lobby.getAlliances().add(alliance);
                lobbyPlayer.setAllianceId(alliance.getAllianceId());
                AllianceCreatedResponse allianceCreatedResponse = AllianceCreatedResponse.builder()
                    .alliance(allianceToResponseConverter.convertToResponse(alliance))
                    .player(lobbyPlayerToResponseConverter.convertPlayer(lobbyPlayer))
                    .build();
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_ALLIANCE_CREATED, allianceCreatedResponse);
            }
            default -> {
                UUID allianceId = uuidConverter.convertEntity(allianceValue);
                lobbyPlayer.setAllianceId(allianceId);
                lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED, lobbyPlayerToResponseConverter.convertPlayer(lobbyPlayer));
            }
        }
    }
}
