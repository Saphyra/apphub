package com.github.saphyra.apphub.service.feature.skyxplore.game.service.map.query;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.map.MapResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@Component
public class MapQueryService {
    private final GameCache gameCache;
    private final UniverseToMapConverter universeToMapConverter;

    public MapResponse getMap(UUID userId) {
        Game game = gameCache.findByUserIdValidated(userId);
        return universeToMapConverter.convert(userId, game.getData());
    }
}
