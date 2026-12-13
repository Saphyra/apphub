package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.rest;

import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.CitizenMoraleProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.Citizen;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation.CitizenAllocation;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation.CitizenAllocationFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class RestProcessHelper {
    private final GameProperties gameProperties;
    private final CitizenAllocationFactory citizenAllocationFactory;

    double getMoraleBasedMultiplier(GameData gameData, UUID citizenId) {
        CitizenMoraleProperties moraleProperties = gameProperties.getCitizen()
            .getMorale();

        Citizen citizen = gameData.getCitizens()
            .findByCitizenIdValidated(citizenId);

        double result = (double) moraleProperties.getWorkEfficiencyDropUnder() / citizen.getMorale();

        log.debug("Morale Priority multiplier is {}, when the citizen has {} morale.", result, citizen.getMorale());

        return result;
    }

    void allocateCitizen(GameData gameData, UUID processId, UUID citizenId) {
        CitizenAllocation citizenAllocation = citizenAllocationFactory.create(citizenId, processId);

        gameData.getCitizenAllocations()
            .add(citizenAllocation);
    }

    void releaseCitizen(GameData gameData, UUID processId) {
        gameData.getCitizenAllocations()
            .findByProcessId(processId)
            .ifPresent(citizenAllocation -> gameData.getCitizenAllocations().remove(citizenAllocation));
    }

    void increaseMorale(GameData gameData, UUID citizenId) {
        Citizen citizen = gameData.getCitizens()
            .findByCitizenIdValidated(citizenId);

        int moraleRegen = gameProperties.getCitizen()
            .getMorale()
            .getRegenPerTick();

        citizen.increaseMorale(moraleRegen);
    }
}
