package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.rest;


import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.Citizen;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.ProcessFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.ProcessParamKeys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestProcessFactory implements ProcessFactory {
    private final ApplicationContextProxy applicationContextProxy;
    private final IdGenerator idGenerator;

    @Override
    public ProcessType getType() {
        return ProcessType.REST;
    }

    public RestProcess create(Game game, Citizen citizen, int restForTicks) {
        return RestProcess.builder()
            .processId(idGenerator.randomUuid())
            .status(ProcessStatus.CREATED)
            .gameData(game.getData())
            .game(game)
            .citizenId(citizen.getCitizenId())
            .location(citizen.getLocation())
            .restForTicks(restForTicks)
            .restedForTicks(0)
            .existing(false)
            .applicationContextProxy(applicationContextProxy)
            .build();
    }

    @Override
    public RestProcess createFromModel(Game game, ProcessDto model) {
        return RestProcess.builder()
            .processId(model.getProcessId())
            .status(model.getStatus())
            .gameData(game.getData())
            .citizenId(model.getExternalReference())
            .location(model.getLocation())
            .restForTicks(Integer.parseInt(model.getData().get(ProcessParamKeys.REST_FOR_TICKS)))
            .restedForTicks(Integer.parseInt(model.getData().get(ProcessParamKeys.RESTED_FOR_TICKS)))
            .existing(true)
            .applicationContextProxy(applicationContextProxy)
            .game(game)
            .build();
    }
}
