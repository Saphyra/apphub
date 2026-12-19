package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.DeconstructionResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.util.WorkPointsUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeconstructionConverter {
    private final GameProperties gameProperties;
    private final WorkPointsUtil workPointsUtil;

    public DeconstructionResponse toResponse(GameData gameData, Deconstruction deconstruction, ProcessType processType) {
        return DeconstructionResponse.builder()
            .deconstructionId(deconstruction.getDeconstructionId())
            .requiredWorkPoints(gameProperties.getDeconstruction().getRequiredWorkPoints())
            .currentWorkPoints(workPointsUtil.getCompletedWorkPoints(gameData, deconstruction.getDeconstructionId(), processType))
            .build();
    }
}
