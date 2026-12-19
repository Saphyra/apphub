package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.creation;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.AiPlayer;
import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerStatus;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.AllianceDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyAlliance;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyPlayer;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
class LobbyFactory {
    private final DateTimeUtil dateTimeUtil;
    private final IdGenerator idGenerator;
    private final GameSettingsProperties gameSettingsProperties;
    private final AllianceDao allianceDao;

    Lobby createForNewGame(UUID userId, String lobbyName) {
        Map<UUID, LobbyPlayer> players = new ConcurrentHashMap<>();
        players.put(userId, LobbyPlayer.builder().userId(userId).status(LobbyPlayerStatus.NOT_READY).build());

        return Lobby.builder()
            .lobbyId(idGenerator.randomUuid())
            .type(LobbyType.NEW_GAME)
            .lobbyName(lobbyName)
            .host(userId)
            .players(players)
            .lastAccess(dateTimeUtil.getCurrentDateTime())
            .settings(gameSettingsProperties.createDefaultSettings())
            .build();
    }

    Lobby createForLoadGame(UUID host, UUID gameId, UUID gameSaveId, GameDto game, List<Player> players) {
        Map<UUID, LobbyPlayer> lobbyPlayers = new ConcurrentHashMap<>();
        LobbyPlayer hostPlayer = LobbyPlayer.builder()
            .userId(host)
            .status(LobbyPlayerStatus.NOT_READY)
            .allianceId(getHostAllianceId(host, players))
            .build();
        lobbyPlayers.put(host, hostPlayer);

        return Lobby.builder()
            .lobbyId(idGenerator.randomUuid())
            .gameId(gameId)
            .gameSaveId(gameSaveId)
            .host(host)
            .type(LobbyType.LOAD_GAME)
            .lobbyName(game.getName())
            .alliances(mapAlliances(gameId))
            .lastAccess(dateTimeUtil.getCurrentDateTime())
            .players(lobbyPlayers)
            .expectedPlayers(players.stream().map(Player::getUserId).collect(Collectors.toList()))
            .ais(getAiPlayers(players))
            .build();
    }

    private  List<AiPlayer> getAiPlayers(List<Player> players) {
        return players.stream()
            .map(player -> AiPlayer.builder()
                .userId(player.getUserId())
                .name(player.getPlayerName())
                .allianceId(player.getAllianceId())
                .build())
            .toList();
    }

    private UUID getHostAllianceId(UUID host, List<Player> players) {
        return players.stream()
            .filter(player -> player.getUserId().equals(host))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Host " + host + " not found in players: " + players))
            .getAllianceId();
    }

    private List<LobbyAlliance> mapAlliances(UUID gameId) {
        return allianceDao.getByGameId(gameId)
            .stream()
            .map(alliance -> LobbyAlliance.builder()
                .allianceId(alliance.getAllianceId())
                .allianceName(alliance.getAllianceName())
                .build()
            )
            .collect(Collectors.toList());
    }
}
