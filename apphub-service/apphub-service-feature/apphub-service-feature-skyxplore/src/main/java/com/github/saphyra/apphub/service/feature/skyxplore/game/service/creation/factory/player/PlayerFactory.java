package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.player;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.AiPlayer;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlayerFactory {
    private final IdGenerator idGenerator;
    private final CharacterDao characterDao;

    public Map<UUID, Player> create(UUID gameId, Map<UUID, UUID> members) {
        return members.entrySet()
            .stream()
            .map(entry -> create(gameId, entry.getKey(), false, entry.getValue(), characterDao.findByIdValidated(entry.getKey()).getName()))
            .collect(Collectors.toMap(Player::getUserId, Function.identity()));
    }

    public Player createAi(UUID gameId, AiPlayer aiPlayer) {
        return create(gameId, aiPlayer.getUserId(), true, aiPlayer.getAllianceId(), aiPlayer.getName());
    }

    private Player create(UUID gameId, UUID userId, boolean ai, UUID allianceId, String username) {
        log.debug("Creating player with name {}", username);
        Player player = Player.builder()
            .playerId(idGenerator.randomUuid())
            .gameId(gameId)
            .userId(userId)
            .playerName(username)
            .allianceId(allianceId)
            .ai(ai)
            .connected(ai)
            .build();
        log.debug("Player generated: {}", player);
        return player;
    }
}
