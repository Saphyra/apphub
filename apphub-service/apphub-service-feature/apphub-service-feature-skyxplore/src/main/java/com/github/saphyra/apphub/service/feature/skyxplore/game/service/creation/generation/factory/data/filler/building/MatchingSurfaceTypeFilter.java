package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.generation.factory.data.filler.building;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SurfaceType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.Surface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
class MatchingSurfaceTypeFilter {
    List<Surface> getSurfacesWithMatchingType(Collection<Surface> surfaces, SurfaceType surfaceType) {
        return surfaces.stream()
            .filter(surface -> surface.getSurfaceType().equals(surfaceType))
            .collect(Collectors.toList());
    }
}
