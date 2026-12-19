package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.ConstructionAreaOverviewResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.Surface;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface.construction_area.ConstructionAreaOverviewQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class BuildingsSummaryQueryService {
    private final GameCache gameCache;
    private final ConstructionAreaOverviewQueryService constructionAreaOverviewQueryService;

    public Map<String, List<ConstructionAreaOverviewResponse>> getBuildingsSummary(UUID userId, UUID planetId) {
        GameData gameData = gameCache.findByUserIdValidated(userId)
            .getData();
        return gameData.getSurfaces()
            .getByPlanetId(planetId)
            .stream()
            .collect(Collectors.groupingBy(Surface::getSurfaceType))
            .entrySet()
            .stream()
            .collect(Collectors.toMap(
                entry -> entry.getKey().name(),
                entry -> constructionAreaOverviewQueryService.getConstructionAreaOverview(gameData, entry.getValue())
            ));
    }
}
