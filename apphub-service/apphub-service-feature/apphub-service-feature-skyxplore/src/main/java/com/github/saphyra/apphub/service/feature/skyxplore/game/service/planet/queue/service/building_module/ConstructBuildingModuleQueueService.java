package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.queue.service.building_module;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.QueueItemType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.Construction;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.ConstructionConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.queue.QueueItem;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.queue.service.QueueService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface.construction_area.building_module.CancelConstructionOfBuildingModuleService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.util.WorkPointsUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
class ConstructBuildingModuleQueueService implements QueueService {
    private final GameCache gameCache;
    private final ConstructionConverter constructionConverter;
    private final CancelConstructionOfBuildingModuleService cancelConstructionOfBuildingModuleService;
    private final WorkPointsUtil workPointsUtil;

    @Override
    public QueueItemType getType() {
        return QueueItemType.CONSTRUCT_BUILDING_MODULE;
    }

    @Override
    public List<QueueItem> getQueue(GameData gameData, UUID location) {
        return gameData.getConstructions()
            .stream()
            .filter(construction -> gameData.getBuildingModules().findById(construction.getExternalReference()).isPresent())
            .map(construction -> QueueItem.builder()
                .itemId(construction.getConstructionId())
                .type(getType())
                .requiredWorkPoints(construction.getRequiredWorkPoints())
                .currentWorkPoints(workPointsUtil.getCompletedWorkPoints(gameData, construction.getConstructionId(), ProcessType.CONSTRUCT_BUILDING_MODULE))
                .priority(construction.getPriority())
                .data(Map.of("dataId", gameData.getBuildingModules().findByIdValidated(construction.getExternalReference()).getDataId()))
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public void setPriority(UUID userId, UUID planetId, UUID itemId, Integer priority) {
        Game game = gameCache.findByUserIdValidated(userId);
        GameData gameData = game.getData();

        Construction construction = gameData.getConstructions()
            .findByIdValidated(itemId);

        game.getEventLoop()
            .processWithWait(() -> {
                construction.setPriority(priority);

                game.getProgressDiff()
                    .save(constructionConverter.toModel(gameData.getGameId(), construction));
            })
            .getOrThrow();
    }

    @Override
    public void cancel(UUID userId, UUID planetId, UUID itemId) {
        cancelConstructionOfBuildingModuleService.cancelConstruction(userId, itemId);
    }
}
