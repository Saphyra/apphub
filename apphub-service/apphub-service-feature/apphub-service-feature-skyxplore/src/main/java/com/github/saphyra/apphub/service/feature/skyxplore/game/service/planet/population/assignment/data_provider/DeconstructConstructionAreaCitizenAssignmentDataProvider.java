package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.population.assignment.data_provider;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.Process;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class DeconstructConstructionAreaCitizenAssignmentDataProvider implements CitizenAssignmentDataProvider {
    @Override
    public ProcessType getType() {
        return ProcessType.DECONSTRUCT_CONSTRUCTION_AREA;
    }

    @Override
    public Object getData(GameData gameData, Process process) {
        UUID constructionAreaId = gameData.getDeconstructions()
            .findByIdValidated(process.getExternalReference())
            .getExternalReference();
        return gameData.getConstructionAreas()
            .findByIdValidated(constructionAreaId)
            .getDataId();
    }
}
