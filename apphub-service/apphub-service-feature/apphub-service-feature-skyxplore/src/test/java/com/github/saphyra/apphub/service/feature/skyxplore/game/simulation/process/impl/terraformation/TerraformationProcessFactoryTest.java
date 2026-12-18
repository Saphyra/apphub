package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.terraformation;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.Construction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class TerraformationProcessFactoryTest {
    private static final UUID LOCATION = UUID.randomUUID();
    private static final UUID PROCESS_ID = UUID.randomUUID();
    private static final UUID TERRAFORMATION_ID = UUID.randomUUID();

    @Mock
    private IdGenerator idGenerator;

    @Mock
    private ApplicationContextProxy applicationContextProxy;

    @InjectMocks
    private TerraformationProcessFactory underTest;

    @Mock
    private GameData gameData;

    @Mock
    private Construction terraformation;

    @Mock
    private ProcessDto model;

    @Mock
    private Game game;

    @Test
    void create() {
        given(idGenerator.randomUuid()).willReturn(PROCESS_ID);
        given(terraformation.getConstructionId()).willReturn(TERRAFORMATION_ID);

        TerraformationProcess result = underTest.create(game, LOCATION, terraformation);

        assertThat(result.getProcessId()).isEqualTo(PROCESS_ID);
        assertThat(result.getExternalReference()).isEqualTo(TERRAFORMATION_ID);
        assertThat(result.getStatus()).isEqualTo(ProcessStatus.CREATED);
        assertThat(result.isExisting()).isFalse();
    }

    @Test
    void getType() {
        assertThat(underTest.getType()).isEqualTo(ProcessType.TERRAFORMATION);
    }

    @Test
    void createFromModel() {
        given(model.getProcessId()).willReturn(PROCESS_ID);
        given(model.getLocation()).willReturn(LOCATION);
        given(model.getExternalReference()).willReturn(TERRAFORMATION_ID);
        given(model.getStatus()).willReturn(ProcessStatus.DONE);

        TerraformationProcess result = underTest.createFromModel(game, model);

        assertThat(result.getProcessId()).isEqualTo(PROCESS_ID);
        assertThat(result.getExternalReference()).isEqualTo(TERRAFORMATION_ID);
        assertThat(result.getStatus()).isEqualTo(ProcessStatus.DONE);
        assertThat(result.isExisting()).isTrue();
    }
}