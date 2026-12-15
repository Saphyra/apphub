package com.github.saphyra.apphub.service.feature.skyxplore.data;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.AllianceModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.PlayerModel;
import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.AiPlayer;
import com.github.saphyra.apphub.api.feature.skyxplore.response.game.GameViewForLobbyCreation;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.AllianceConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.AllianceDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
//TODO Streamline queries to caller
public class GameViewForLobbyCreationQueryService {
    private final GameDao gameDao;
    private final PlayerDao playerDao;
    private final AllianceDao allianceDao;
    private final PlayerConverter playerConverter;
    private final AllianceConverter allianceConverter;

    public GameViewForLobbyCreation getView(UUID host, UUID gameId) {
        GameDto gameDto = gameDao.findByIdValidated(gameId);

        if (!gameDto.getHost().equals(host)) {
            throw ExceptionFactory.forbiddenOperation(host + " has no access to game " + gameId);
        }

        if (gameDto.isMarkedForDeletion()) {
            throw ExceptionFactory.notLoggedException(HttpStatus.LOCKED, ErrorCode.GAME_DELETED, gameId + " is marked for deletion.");
        }

        List<Player> allPlayers = playerDao.getByGameId(gameId);
        Map<UUID, PlayerModel> players = fetchPlayers(allPlayers);

        return GameViewForLobbyCreation.builder()
            .hostAllianceId(players.get(host).getAllianceId())
            .name(gameDto.getName())
            .alliances(getAlliances(gameId))
            .players(new ArrayList<>(players.values()))
            .ais(fetchAis(allPlayers))
            .build();
    }

    private List<AllianceModel> getAlliances(UUID gameId) {
        return allianceDao.getByGameId(gameId)
            .stream()
            .map(allianceConverter::toModel)
            .toList();
    }

    private List<AiPlayer> fetchAis(List<Player> allPlayers) {
        return allPlayers.stream()
            .filter(Player::isAi)
            .map(playerModel -> AiPlayer.builder()
                .userId(playerModel.getUserId())
                .name(playerModel.getPlayerName())
                .allianceId(playerModel.getAllianceId())
                .build())
            .collect(Collectors.toList());
    }

    private Map<UUID, PlayerModel> fetchPlayers(List<Player> allPlayers) {
        return allPlayers.stream()
            .filter(playerModel -> !playerModel.isAi())
            .collect(Collectors.toMap(Player::getUserId, playerConverter::toModel));
    }
}
