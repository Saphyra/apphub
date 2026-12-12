package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.terraformation;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameItemType;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SkillType;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SurfaceType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameProgressDiff;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.construction.Construction;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.Surface;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.SurfaceConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage.AllocationRemovalService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage.StoredResourceService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.resource_request.ResourceRequestProcessFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.impl.work.WorkProcessFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class TerraformationProcessHelper {
    private final WorkProcessFactory workProcessFactory;
    private final AllocationRemovalService allocationRemovalService;
    private final ResourceRequestProcessFactory resourceRequestProcessFactory;
    private final StoredResourceService storedResourceService;
    private final SurfaceConverter surfaceConverter;

    public void createResourceRequestProcess(Game game, UUID location, UUID processId, UUID constructionId) {
        game.getData()
            .getReservedStorages()
            .getByExternalReference(constructionId)
            .forEach(reservedStorage -> resourceRequestProcessFactory.save(game, location, processId, reservedStorage.getReservedStorageId()));
    }

    void startWork(Game game, UUID processId, UUID constructionId) {
        Construction construction = game.getData()
            .getConstructions()
            .findByIdValidated(constructionId);

        storedResourceService.useResources(game.getProgressDiff(), game.getData(), constructionId);

        workProcessFactory.save(game, construction.getLocation(), processId, construction.getRequiredWorkPoints(), SkillType.BUILDING);
    }

    void finishConstruction(GameProgressDiff progressDiff, GameData gameData, UUID constructionId) {
        log.info("Finishing constructionArea construction...");
        Construction construction = gameData.getConstructions()
            .findByIdValidated(constructionId);

        allocationRemovalService.removeAllocationsAndReservations(progressDiff, gameData, constructionId);

        Surface surface = gameData.getSurfaces()
            .findByIdValidated(construction.getExternalReference());

        surface.setSurfaceType(SurfaceType.valueOf(construction.getData()));
        progressDiff.save(surfaceConverter.toModel(gameData.getGameId(), surface));

        gameData.getConstructions()
            .remove(construction);
        progressDiff.delete(constructionId, GameItemType.CONSTRUCTION, construction.isExisting());
    }
}
