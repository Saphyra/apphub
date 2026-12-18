package com.github.saphyra.apphub.service.feature.skyxplore.game.util;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.work.WorkProcess;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WorkPointsUtil {
    public Integer getCompletedWorkPoints(GameData gameData, UUID externalReference, ProcessType processType) {
        return gameData.getProcesses()
            .findByExternalReferenceAndType(externalReference, processType)
            .map(process -> gameData.getProcesses().getByExternalReferenceAndType(process.getProcessId(), ProcessType.WORK))
            .stream()
            .flatMap(Collection::stream)
            .map(process -> (WorkProcess) process)
            .mapToInt(WorkProcess::getCompletedWorkPoints)
            .sum();
    }
}
