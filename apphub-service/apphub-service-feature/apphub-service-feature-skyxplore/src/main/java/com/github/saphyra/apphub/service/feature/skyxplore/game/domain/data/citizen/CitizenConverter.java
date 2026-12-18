package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.citizen.CitizenResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.skill.SkillConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.population.assignment.CitizenAssignmentProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class CitizenConverter {
    private final SkillConverter skillConverter;
    private final StatConverter statConverter;
    private final CitizenAssignmentProvider citizenAssignmentProvider;

    public List<CitizenResponse> toResponse(GameData gameData, List<Citizen> citizens) {
        return citizens.stream()
            .map(citizen -> toResponse(gameData, citizen))
            .collect(Collectors.toList());
    }

    public CitizenResponse toResponse(GameData gameData, Citizen citizen) {
        return CitizenResponse.builder()
            .citizenId(citizen.getCitizenId())
            .name(citizen.getName())
            .skills(skillConverter.toResponse(gameData, citizen.getCitizenId()))
            .stats(statConverter.convert(citizen))
            .assignment(citizenAssignmentProvider.getAssignment(gameData, citizen.getCitizenId()))
            .build();
    }
}
