package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.population.assignment.data_provider;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.Process;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.rest.RestProcess;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
class RestCitizenAssignmentDataProvider implements CitizenAssignmentDataProvider {
    @Override
    public ProcessType getType() {
        return ProcessType.REST;
    }

    @Override
    public Object getData(GameData gameData, Process process) {
        RestProcess restProcess = (RestProcess) process;
        return Map.of(
            "restForTicks", restProcess.getRestForTicks(),
            "restedForTicks", restProcess.getRestedForTicks()
        );
    }
}
