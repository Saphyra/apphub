package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.construct_construction_area;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.building.construction_area.ConstructionAreaDataService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage.StoredResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class ConstructConstructionAreaProcessConditions {
    private final ConstructionAreaDataService constructionAreaDataService;
    private final StoredResourceService storedResourceService;

    boolean resourcesAvailable(GameData gameData, UUID processId, UUID constructionId) {
        UUID constructionAreaId = gameData.getConstructions()
            .findByIdValidated(constructionId)
            .getExternalReference();
        String dataId = gameData.getConstructionAreas()
            .findByIdValidated(constructionAreaId)
            .getDataId();
        Map<String, Integer> requiredResources = constructionAreaDataService.get(dataId)
            .getConstructionRequirements()
            .getRequiredResources();

        return requiredResources.entrySet()
            .stream()
            .allMatch(entry -> hasEnough(gameData, processId, entry.getKey(), entry.getValue()));
    }

    private boolean hasEnough(GameData gameData, UUID processId, String dataId, Integer amount) {
        int available = storedResourceService.count(gameData, dataId, processId);
        log.info("There is {} of {} available. Needed: {}", available, dataId, amount);
        return available >= amount;
    }

    boolean hasWorkProcesses(GameData gameData, UUID processId) {
        return !gameData.getProcesses()
            .getByExternalReferenceAndType(processId, ProcessType.WORK)
            .isEmpty();
    }

    boolean workFinished(GameData gameData, UUID processId) {
        return gameData.getProcesses()
            .getByExternalReferenceAndType(processId, ProcessType.WORK)
            .stream()
            .allMatch(process -> process.getStatus() == ProcessStatus.DONE);
    }
}
