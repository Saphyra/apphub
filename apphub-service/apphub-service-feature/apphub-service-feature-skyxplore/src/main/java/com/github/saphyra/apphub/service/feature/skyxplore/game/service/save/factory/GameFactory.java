package com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory;

import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.common.GameCreationDetails;
import com.github.saphyra.apphub.service.feature.skyxplore.config.SkyXploreProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory.data.GameDataFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory.data.GameDataLoader;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory.player.AiFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory.player.PlayerFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoopFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameFactory {
    private final GameDataFactory gameDataFactory;
    private final ChatFactory chatFactory;
    private final PlayerFactory playerFactory;
    private final AiFactory aiFactory;
    private final EventLoopFactory eventLoopFactory;
    private final PlayerDao playerDao;
    private final DateTimeUtil dateTimeUtil;
    private final SkyXploreProperties configuration;
    private final GameDataLoader gameDataLoader;

    public Game create(GameCreationDetails request, UUID gameId) {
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
            .build();

        log.info("Game generated.");

        return result;
    }

    public Game create(GameDto gameDto, UUID storedFileId) {
        UUID gameId = gameDto.getGameId();

        Map<UUID, Player> players = playerDao.getByGameId(gameId)
            .stream()
            .collect(Collectors.toMap(Player::getUserId, player -> player));

        Game game =  Game.builder()
            .gameId(gameId)
            .gameName(gameDto.getName())
            .host(gameDto.getHost())
            .players(players)
            .chat(chatFactory.create(players.values()))
            .eventLoop(eventLoopFactory.create())
            .expiresAt(dateTimeUtil.getCurrentDateTime().plusSeconds(configuration.getAbandonedGameExpirationSeconds()))
            .build();

        game.setData(gameDataLoader.load(game, storedFileId));

        return game;
    }
}
