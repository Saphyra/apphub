package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.construct_construction_area;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.Construction;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.ProcessFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConstructConstructionAreaProcessFactory implements ProcessFactory {
    private final IdGenerator idGenerator;
    private final ApplicationContextProxy applicationContextProxy;

    @Override
    public ProcessType getType() {
        return ProcessType.CONSTRUCT_CONSTRUCTION_AREA;
    }

    @Override
    public ConstructConstructionAreaProcess createFromModel(Game game, ProcessDto model) {
        return ConstructConstructionAreaProcess.builder()
            .processId(model.getProcessId())
            .constructionId(model.getExternalReference())
            .status(model.getStatus())
            .location(model.getLocation())
            .existing(true)
            .game(game)
            .applicationContextProxy(applicationContextProxy)
            .build();
    }

    public ConstructConstructionAreaProcess create(Game game, Construction construction) {
        return ConstructConstructionAreaProcess.builder()
            .processId(idGenerator.randomUuid())
            .constructionId(construction.getConstructionId())
            .status(ProcessStatus.CREATED)
            .location(construction.getLocation())
            .existing(false)
            .game(game)
            .applicationContextProxy(applicationContextProxy)
            .build();
    }
}
