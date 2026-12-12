package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.population;

import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.Citizen;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen.CitizenConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Component
@RequiredArgsConstructor
@Slf4j
class RenameCitizenService {
    private final GameCache gameCache;
    private final CitizenConverter citizenConverter;

    void renameCitizen(UUID userId, UUID citizenId, String newName) {
        if (isBlank(newName)) {
            throw ExceptionFactory.invalidParam("value", "must not be null or blank");
        }

        if (newName.length() > 30) {
            throw ExceptionFactory.invalidParam("value", "too long");
        }

        Game game = gameCache.findByUserIdValidated(userId);
        Citizen citizen = game.getData()
            .getCitizens()
            .findByCitizenIdValidated(citizenId);

        game.getEventLoop()
            .processWithWait(() -> {
                citizen.setName(newName);
                game.getProgressDiff()
                    .save(citizenConverter.toModel(game.getGameId(), citizen));
            })
            .getOrThrow();
    }
}
