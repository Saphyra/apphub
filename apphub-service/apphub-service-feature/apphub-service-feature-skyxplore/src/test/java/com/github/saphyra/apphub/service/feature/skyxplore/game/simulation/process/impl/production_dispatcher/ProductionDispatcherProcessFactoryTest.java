package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.production_dispatcher;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.processes.Processes;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.ProcessParamKeys;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class ProductionDispatcherProcessFactoryTest {
    private static final UUID LOCATION = UUID.randomUUID();
    private static final UUID EXTERNAL_REFERENCE = UUID.randomUUID();
    private static final UUID PRODUCTION_REQUEST_ID = UUID.randomUUID();
    private static final UUID PROCESS_ID = UUID.randomUUID();
    private static final String PRODUCTION_REQUEST_ID_STRING = "production-request-id";

    @Mock
    private UuidConverter uuidConverter;

    @Mock
    private IdGenerator idGenerator;

    @SuppressWarnings("unused")
    @Mock
    private ApplicationContextProxy applicationContextProxy;

    @InjectMocks
    private ProductionDispatcherProcessFactory underTest;

    @Mock
    private Game game;

    @Mock
    private GameData gameData;

    @Mock
    private Processes processes;

    @Mock
    private ProcessDto processDto;

    @Test
    void getType() {
        assertThat(underTest.getType()).isEqualTo(ProcessType.PRODUCTION_DISPATCHER);
    }

    @Test
    void createFromModel() {
        given(processDto.getProcessId()).willReturn(PROCESS_ID);
        given(processDto.getStatus()).willReturn(ProcessStatus.IN_PROGRESS);
        given(processDto.getExternalReference()).willReturn(EXTERNAL_REFERENCE);
        given(processDto.getData()).willReturn(Map.of(ProcessParamKeys.PRODUCTION_REQUEST_ID, PRODUCTION_REQUEST_ID_STRING));
        given(uuidConverter.convertEntity(PRODUCTION_REQUEST_ID_STRING)).willReturn(PRODUCTION_REQUEST_ID);
        given(processDto.getLocation()).willReturn(LOCATION);

        ProductionDispatcherProcess result = underTest.createFromModel(game, processDto);

        assertThat(result)
            .returns(PROCESS_ID, ProductionDispatcherProcess::getProcessId)
            .returns(ProcessType.PRODUCTION_DISPATCHER, ProductionDispatcherProcess::getType)
            .returns(ProcessStatus.IN_PROGRESS, ProductionDispatcherProcess::getStatus)
            .returns(EXTERNAL_REFERENCE, ProductionDispatcherProcess::getExternalReference)
            .returns(true, ProductionDispatcherProcess::isExisting);
    }

    @Test
    void save() {
        given(idGenerator.randomUuid()).willReturn(PROCESS_ID);
        given(game.getData()).willReturn(gameData);
        given(gameData.getProcesses()).willReturn(processes);

        ProductionDispatcherProcess result = underTest.save(game, LOCATION, EXTERNAL_REFERENCE, PRODUCTION_REQUEST_ID);

        then(processes).should().add(result);

        assertThat(result)
            .returns(PROCESS_ID, ProductionDispatcherProcess::getProcessId)
            .returns(ProcessType.PRODUCTION_DISPATCHER, ProductionDispatcherProcess::getType)
            .returns(ProcessStatus.CREATED, ProductionDispatcherProcess::getStatus)
            .returns(EXTERNAL_REFERENCE, ProductionDispatcherProcess::getExternalReference)
            .returns(false, ProductionDispatcherProcess::isExisting);
    }
}