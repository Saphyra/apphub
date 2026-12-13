package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.GameDataFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.player.AiFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.player.PlayerFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoopFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameFactory {
    private final GameDataFactory gameDataFactory;
    private final ChatFactory chatFactory;
    private final PlayerFactory playerFactory;
    private final AiFactory aiFactory;
    private final EventLoopFactory eventLoopFactory;

    public Game create(SkyXploreGameCreationRequest request, UUID gameId) {
        Map<UUID, Player> players = playerFactory.create(gameId, request.getPlayers());
        aiFactory.generateAis(gameId, request)
            .forEach(player -> players.put(player.getUserId(), player));

        Game result = Game.builder()
            .gameId(gameId)
            .host(request.getHost())
            .players(players)
            .data(gameDataFactory.create(gameId, players.values(), request.getAlliances(), request.getSettings()))
            .chat(chatFactory.create(request.getPlayers()))
            .gameName(request.getGameName())
            .eventLoop(eventLoopFactory.create())
            .markedForDeletion(false)
            .build();

        log.info("Game generated.");

        return result;
    }
}
