package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.population;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.citizen.CitizenResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.CitizenConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class PopulationQueryService {
    private final GameCache gameCache;
    private final CitizenConverter citizenToResponseConverter;

    public List<CitizenResponse> getPopulation(UUID userId, UUID planetId) {
        GameData gameData = gameCache.findByUserIdValidated(userId)
            .getData();

        return gameData.getCitizens()
            .getByLocation(planetId)
            .stream()
            .map(citizen -> citizenToResponseConverter.toResponse(gameData, citizen))
            .collect(Collectors.toList());
    }
}
