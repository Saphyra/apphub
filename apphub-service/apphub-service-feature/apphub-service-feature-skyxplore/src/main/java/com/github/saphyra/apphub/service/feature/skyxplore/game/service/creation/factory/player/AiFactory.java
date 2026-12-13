package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.player;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiFactory {
    private final PlayerFactory playerFactory;

    public List<Player> generateAis(UUID gameId, SkyXploreGameCreationRequest request) {
        return request.getAis()
            .stream()
            .map(ai -> playerFactory.createAi(gameId, ai))
            .toList();
    }
}
