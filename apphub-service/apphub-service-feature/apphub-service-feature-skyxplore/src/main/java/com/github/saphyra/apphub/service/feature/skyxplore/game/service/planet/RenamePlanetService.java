package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet;

import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.planet.Planet;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.planet.PlanetConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Component
@RequiredArgsConstructor
@Slf4j
class RenamePlanetService {
    private final GameCache gameCache;
    private final PlanetConverter planetConverter;

    void rename(UUID userId, UUID planetId, String newName) {
        if (isBlank(newName)) {
            throw ExceptionFactory.invalidParam("newName", "must not be null or blank");
        }

        if (newName.length() > 20) {
            throw ExceptionFactory.invalidParam("newName", "too long");
        }

        Game game = gameCache.findByUserIdValidated(userId);
        Planet planet = game.getData()
            .getPlanets()
            .get(planetId);

        game.getEventLoop()
            .processWithWait(() -> {
                planet.getCustomNames()
                    .put(userId, newName);

                game.getProgressDiff()
                    .save(planetConverter.toModel(game.getGameId(), planet));
            })
            .getOrThrow();
    }
}
