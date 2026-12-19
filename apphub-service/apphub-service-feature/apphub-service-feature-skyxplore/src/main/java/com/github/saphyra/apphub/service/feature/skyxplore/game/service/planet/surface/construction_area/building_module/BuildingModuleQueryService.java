package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface.construction_area.building_module;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.building.BuildingModuleResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.building.module.BuildingModuleDataService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.ConstructionConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction.DeconstructionConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class BuildingModuleQueryService {
    private final BuildingModuleDataService buildingModuleDataService;
    private final GameCache gameCache;
    private final ConstructionConverter constructionConverter;
    private final DeconstructionConverter deconstructionConverter;

    public List<BuildingModuleResponse> getBuildingModulesOfConstructionArea(UUID userId, UUID constructionAreaId) {
        GameData gameData = gameCache.findByUserIdValidated(userId)
            .getData();

        return gameData.getBuildingModules()
            .getByConstructionAreaId(constructionAreaId)
            .stream()
            .map(buildingModule -> BuildingModuleResponse.builder()
                .buildingModuleId(buildingModule.getBuildingModuleId())
                .dataId(buildingModule.getDataId())
                .buildingModuleCategory(buildingModuleDataService.get(buildingModule.getDataId()).getCategory().name())
                .construction(gameData.getConstructions()
                    .findByExternalReference(buildingModule.getBuildingModuleId())
                    .map(construction -> constructionConverter.toResponse(gameData, construction, ProcessType.CONSTRUCT_BUILDING_MODULE))
                    .orElse(null)
                )
                .deconstruction(gameData.getDeconstructions()
                    .findByExternalReference(buildingModule.getBuildingModuleId())
                    .map(deconstruction -> deconstructionConverter.toResponse(gameData, deconstruction, ProcessType.DECONSTRUCT_BUILDING_MODULE))
                    .orElse(null)
                )
                .build())
            .collect(Collectors.toList());
    }
}
