package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.deconstruct_building_module;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction.Deconstruction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class DeconstructBuildingModuleProcessFactoryTest {
    private static final UUID PROCESS_ID = UUID.randomUUID();
    private static final UUID DECONSTRUCTION_ID = UUID.randomUUID();
    private static final UUID LOCATION = UUID.randomUUID();

    @Mock
    private IdGenerator idGenerator;

    @Mock
    private ApplicationContextProxy applicationContextProxy;

    @InjectMocks
    private DeconstructBuildingModuleProcessFactory underTest;

    @Mock
    private Game game;

    @Mock
    private GameData gameData;

    @Mock
    private ProcessDto model;

    @Mock
    private Deconstruction deconstruction;

    @Test
    void getType() {
        assertThat(underTest.getType()).isEqualTo(ProcessType.DECONSTRUCT_BUILDING_MODULE);
    }

    @Test
    void createFromModel() {
        given(model.getProcessId()).willReturn(PROCESS_ID);
        given(model.getExternalReference()).willReturn(DECONSTRUCTION_ID);
        given(model.getStatus()).willReturn(ProcessStatus.DONE);
        given(model.getLocation()).willReturn(LOCATION);

        assertThat(underTest.createFromModel(game, model))
            .returns(PROCESS_ID, DeconstructBuildingModuleProcess::getProcessId)
            .returns(DECONSTRUCTION_ID, DeconstructBuildingModuleProcess::getExternalReference)
            .returns(ProcessStatus.DONE, DeconstructBuildingModuleProcess::getStatus)
            .returns(true, DeconstructBuildingModuleProcess::isExisting);
    }

    @Test
    void create() {
        given(idGenerator.randomUuid()).willReturn(PROCESS_ID);
        given(deconstruction.getDeconstructionId()).willReturn(DECONSTRUCTION_ID);
        given(deconstruction.getLocation()).willReturn(LOCATION);

        assertThat(underTest.create(game, deconstruction))
            .returns(PROCESS_ID, DeconstructBuildingModuleProcess::getProcessId)
            .returns(DECONSTRUCTION_ID, DeconstructBuildingModuleProcess::getExternalReference)
            .returns(ProcessStatus.CREATED, DeconstructBuildingModuleProcess::getStatus)
            .returns(false, DeconstructBuildingModuleProcess::isExisting);
    }
}