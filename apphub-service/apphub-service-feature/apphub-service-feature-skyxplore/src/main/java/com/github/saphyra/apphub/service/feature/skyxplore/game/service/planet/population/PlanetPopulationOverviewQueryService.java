package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.population;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.PlanetPopulationOverviewResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage.StorageCapacityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlanetPopulationOverviewQueryService {
    private final GameCache gameCache;
    private final StorageCapacityService storageCapacityService;

    public PlanetPopulationOverviewResponse getPopulationOverview(UUID userId, UUID planetId) {
        GameData gameData = gameCache.findByUserIdValidated(userId)
            .getData();

        int population = gameData.getCitizens()
            .getByLocation(planetId)
            .size();
        int capacity = storageCapacityService.calculateDwellingCapacity(gameData, planetId);

        return PlanetPopulationOverviewResponse.builder()
            .population(population)
            .capacity(capacity)
            .build();
    }
}
