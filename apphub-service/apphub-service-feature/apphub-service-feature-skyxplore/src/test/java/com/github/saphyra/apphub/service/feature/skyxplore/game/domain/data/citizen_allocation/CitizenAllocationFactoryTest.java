package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation;

import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class CitizenAllocationFactoryTest {
    private static final UUID CITIZEN_ALLOCATION_ID = UUID.randomUUID();
    private static final UUID CITIZEN_ID = UUID.randomUUID();
    private static final UUID PROCESS_ID = UUID.randomUUID();

    @Mock
    private IdGenerator idGenerator;

    @InjectMocks
    private CitizenAllocationFactory underTest;

    @Mock
    private GameData gameData;

    @Mock
    private CitizenAllocations citizenAllocations;

    @Test
    void create() {
        given(idGenerator.randomUuid()).willReturn(CITIZEN_ALLOCATION_ID);

        CitizenAllocation result = underTest.create(CITIZEN_ID, PROCESS_ID);

        assertThat(result.getCitizenAllocationId()).isEqualTo(CITIZEN_ALLOCATION_ID);
        assertThat(result.getCitizenId()).isEqualTo(CITIZEN_ID);
        assertThat(result.getProcessId()).isEqualTo(PROCESS_ID);
        assertThat(result.isExisting()).isFalse();
    }

    @Test
    void save() {
        given(idGenerator.randomUuid()).willReturn(CITIZEN_ALLOCATION_ID);
        given(gameData.getCitizenAllocations()).willReturn(citizenAllocations);

        CitizenAllocation result = underTest.save(gameData, CITIZEN_ID, PROCESS_ID);

        then(citizenAllocations).should().add(result);

        assertThat(result.getCitizenAllocationId()).isEqualTo(CITIZEN_ALLOCATION_ID);
        assertThat(result.getCitizenId()).isEqualTo(CITIZEN_ID);
        assertThat(result.getProcessId()).isEqualTo(PROCESS_ID);
        assertThat(result.isExisting()).isFalse();
    }
}