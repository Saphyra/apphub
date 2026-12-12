package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.queue.service.terraformation;

import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.Construction;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.ConstructionConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class TerraformationQueueItemPriorityUpdateService {
    private final GameCache gameCache;
    private final ConstructionConverter constructionConverter;

    public void updatePriority(UUID userId, UUID constructionId, Integer priority) {
        Game game = gameCache.findByUserIdValidated(userId);

        Construction terraformation = game.getData()
            .getConstructions()
            .findByIdValidated(constructionId);

        game.getEventLoop()
            .processWithWait(() -> {
                terraformation.setPriority(priority);

                game.getProgressDiff()
                    .save(constructionConverter.toModel(game.getGameId(), terraformation));
            })
            .getOrThrow();
    }
}
