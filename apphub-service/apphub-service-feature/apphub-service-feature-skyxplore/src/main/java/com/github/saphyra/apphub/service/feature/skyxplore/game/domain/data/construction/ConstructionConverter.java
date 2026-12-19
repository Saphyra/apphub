package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.ConstructionResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.util.WorkPointsUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConstructionConverter {
    private final WorkPointsUtil workPointsUtil;

    public ConstructionResponse toResponse(GameData gameData, Construction construction, ProcessType processType) {
        return ConstructionResponse.builder()
            .constructionId(construction.getConstructionId())
            .requiredWorkPoints(construction.getRequiredWorkPoints())
            .currentWorkPoints(workPointsUtil.getCompletedWorkPoints(gameData, construction.getConstructionId(), processType))
            .data(construction.getData())
            .build();
    }
}
