package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.rest;

import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.CitizenMoraleProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.CitizenProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.Citizen;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.Citizens;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation.CitizenAllocation;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation.CitizenAllocationFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation.CitizenAllocations;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RestProcessHelperTest {
    private static final UUID CITIZEN_ID = UUID.randomUUID();
    private static final Integer MORALE = 23;
    private static final Integer WORK_EFFICIENCY_DROP_UNDER = 24;
    private static final UUID PROCESS_ID = UUID.randomUUID();
    private static final Integer REGEN_PER_TICK = 42;

    @Mock
    private GameProperties gameProperties;

    @Mock
    private CitizenAllocationFactory citizenAllocationFactory;

    @InjectMocks
    private RestProcessHelper underTest;

    @Mock
    private GameData gameData;

    @Mock
    private CitizenProperties citizenProperties;

    @Mock
    private CitizenMoraleProperties citizenMoraleProperties;

    @Mock
    private Citizens citizens;

    @Mock
    private Citizen citizen;

    @Mock
    private CitizenAllocations citizenAllocations;

    @Mock
    private CitizenAllocation citizenAllocation;

    @Test
    void getMoraleBasedMultiplier() {
        given(gameProperties.getCitizen()).willReturn(citizenProperties);
        given(citizenProperties.getMorale()).willReturn(citizenMoraleProperties);
        given(gameData.getCitizens()).willReturn(citizens);
        given(citizens.findByCitizenIdValidated(CITIZEN_ID)).willReturn(citizen);
        given(citizen.getMorale()).willReturn(MORALE);
        given(citizenMoraleProperties.getWorkEfficiencyDropUnder()).willReturn(WORK_EFFICIENCY_DROP_UNDER);

        double result = underTest.getMoraleBasedMultiplier(gameData, CITIZEN_ID);

        assertThat(result).isEqualTo((double) WORK_EFFICIENCY_DROP_UNDER / MORALE);
    }

    @Test
    void allocateCitizen() {
        given(citizenAllocationFactory.create(CITIZEN_ID, PROCESS_ID)).willReturn(citizenAllocation);
        given(gameData.getCitizenAllocations()).willReturn(citizenAllocations);

        underTest.allocateCitizen(gameData, PROCESS_ID, CITIZEN_ID);

        verify(citizenAllocations).add(citizenAllocation);
    }

    @Test
    void releaseCitizen() {
        given(gameData.getCitizenAllocations()).willReturn(citizenAllocations);
        given(citizenAllocations.findByProcessId(PROCESS_ID)).willReturn(Optional.of(citizenAllocation));

        underTest.releaseCitizen(gameData, PROCESS_ID);

        verify(citizenAllocations).remove(citizenAllocation);
    }

    @Test
    void increaseMorale() {
        given(gameData.getCitizens()).willReturn(citizens);
        given(citizens.findByCitizenIdValidated(CITIZEN_ID)).willReturn(citizen);
        given(gameProperties.getCitizen()).willReturn(citizenProperties);
        given(citizenProperties.getMorale()).willReturn(citizenMoraleProperties);
        given(citizenMoraleProperties.getRegenPerTick()).willReturn(REGEN_PER_TICK);

        underTest.increaseMorale(gameData, CITIZEN_ID);

        verify(citizen).increaseMorale(REGEN_PER_TICK);
    }
}