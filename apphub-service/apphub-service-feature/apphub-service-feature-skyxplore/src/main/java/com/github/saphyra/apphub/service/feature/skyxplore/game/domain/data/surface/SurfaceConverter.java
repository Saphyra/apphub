package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.ConstructionResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.SurfaceConstructionAreaResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.SurfaceResponse;
import com.github.saphyra.apphub.lib.geometry.Coordinate;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.ConstructionConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction_area.ConstructionAreaConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SurfaceConverter {
    private final ConstructionAreaConverter constructionAreaConverter;
    private final ConstructionConverter constructionConverter;

    public SurfaceResponse toResponse(GameData gameData, UUID surfaceId) {
        Surface surface = gameData.getSurfaces()
            .findByIdValidated(surfaceId);

        return toResponse(gameData, surface);
    }

    public SurfaceResponse toResponse(GameData gameData, Surface surface) {
        Coordinate coordinate = gameData.getCoordinates()
            .findByReferenceIdValidated(surface.getSurfaceId());

        SurfaceConstructionAreaResponse buildingResponse = gameData.getConstructionAreas()
            .findBySurfaceId(surface.getSurfaceId())
            .map(constructionArea -> constructionAreaConverter.toResponse(gameData, constructionArea))
            .orElse(null);

        ConstructionResponse terraformation = gameData.getConstructions()
            .findByExternalReference(surface.getSurfaceId())
            .map(construction -> constructionConverter.toResponse(gameData, construction, ProcessType.TERRAFORMATION))
            .orElse(null);

        return SurfaceResponse.builder()
            .surfaceId(surface.getSurfaceId())
            .coordinate(coordinate)
            .surfaceType(surface.getSurfaceType().name())
            .constructionArea(buildingResponse)
            .terraformation(terraformation)
            .build();
    }
}
