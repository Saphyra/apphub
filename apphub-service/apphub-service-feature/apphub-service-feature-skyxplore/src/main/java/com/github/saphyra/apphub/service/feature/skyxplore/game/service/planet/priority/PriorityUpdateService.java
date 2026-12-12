package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.priority;

import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.PriorityValidator;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.priority.Priority;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.priority.PriorityConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.priority.PriorityType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PriorityUpdateService {
    private final GameCache gameCache;
    private final PriorityValidator priorityValidator;
    private final PriorityConverter priorityConverter;

    public void updatePriority(UUID userId, UUID planetId, String priorityTypeString, Integer newPriority) {
        priorityValidator.validate(newPriority);

        PriorityType priorityType = Optional.ofNullable(PriorityType.fromValue(priorityTypeString))
            .orElseThrow(() -> ExceptionFactory.invalidParam("priorityType", "unknown value"));

        Game game = gameCache.findByUserIdValidated(userId);

        if (!userId.equals(game.getData().getPlanets().findByIdValidated(planetId).getOwner())) {
            throw ExceptionFactory.forbiddenOperation(userId + " cannot modify priority on planet " + planetId);
        }

        Priority priority = game.getData()
            .getPriorities()
            .findByLocationAndType(planetId, priorityType);

        game.getEventLoop()
            .processWithWait(() -> {
                priority.setValue(newPriority);

                game.getProgressDiff()
                    .save(priorityConverter.toModel(game.getGameId(), priority));
            })
            .getOrThrow();
    }
}
