package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction_area;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.SurfaceConstructionAreaResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.ConstructionConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction.DeconstructionConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConstructionAreaConverter {
    private final ConstructionConverter constructionConverter;
    private final DeconstructionConverter deconstructionConverter;

    public SurfaceConstructionAreaResponse toResponse(GameData gameData, ConstructionArea constructionArea) {
        return SurfaceConstructionAreaResponse.builder()
            .constructionAreaId(constructionArea.getConstructionAreaId())
            .dataId(constructionArea.getDataId())
            .construction(gameData.getConstructions()
                .findByExternalReference(constructionArea.getConstructionAreaId())
                .map(construction -> constructionConverter.toResponse(gameData, construction, ProcessType.CONSTRUCT_CONSTRUCTION_AREA))
                .orElse(null)
            )
            .deconstruction(gameData.getDeconstructions()
                .findByExternalReference(constructionArea.getConstructionAreaId())
                .map(deconstruction -> deconstructionConverter.toResponse(gameData, deconstruction, ProcessType.DECONSTRUCT_CONSTRUCTION_AREA))
                .orElse(null)
            )
            .build();
    }
}
