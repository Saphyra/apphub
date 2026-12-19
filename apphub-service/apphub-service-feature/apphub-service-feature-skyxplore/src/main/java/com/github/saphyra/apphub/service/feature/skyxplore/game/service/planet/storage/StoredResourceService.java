package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.building_module.BuildingModule;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResource;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResourceFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface.construction_area.building_module.BuildingModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
@Slf4j
public class StoredResourceService {
    private final StoredResourceFactory storedResourceFactory;
    private final BuildingModuleService buildingModuleService;
    private final StoredResourceAggregator storedResourceAggregator;

    /**
     * Collects the resources available in different depots so they can be picked up by convoys
     */
    public List<StoredResource> prepareBatch(GameData gameData, UUID location, String dataId, int missingResourceAmount) {
        Map<UUID, List<StoredResource>> availableResources = buildingModuleService.getDepots(gameData, location)
            .map(BuildingModule::getBuildingModuleId)
            .flatMap(buildingModuleId -> gameData.getStoredResources().getByContainerId(buildingModuleId).stream())
            //Filter for available resources
            .filter(storedResource -> isNull(storedResource.getAllocatedBy()))
            //Filter for matching resources
            .filter(storedResource -> storedResource.getDataId().equals(dataId))
            .collect(Collectors.groupingBy(StoredResource::getContainerId));

        List<StoredResource> aggregated = storedResourceAggregator.aggregate(gameData, availableResources);

        List<StoredResource> result = new ArrayList<>();
        for (StoredResource storedResource : aggregated) {
            if (missingResourceAmount > 0) {
                if (storedResource.getAmount() <= missingResourceAmount) {
                    result.add(storedResource);
                    missingResourceAmount -= storedResource.getAmount();
                } else {
                    int remaining = storedResource.getAmount() - missingResourceAmount;

                    result.add(split(gameData, storedResource, missingResourceAmount, remaining));
                }
            }
        }

        return result;
    }

    private StoredResource split(GameData gameData, StoredResource base, int missingResourceAmount, int remaining) {
        storedResourceFactory.save(gameData, base.getLocation(), base.getDataId(), remaining, base.getContainerId(), base.getContainerType());

        gameData.getStoredResources()
            .remove(base);

        return storedResourceFactory.save(gameData, base.getLocation(), base.getDataId(), missingResourceAmount, base.getContainerId(), base.getContainerType());
    }


    public int count(GameData gameData, String dataId, UUID allocatedBy) {
        return gameData.getStoredResources()
            .getByAllocatedBy(allocatedBy)
            .stream()
            .filter(storedResource -> storedResource.getDataId().equals(dataId))
            .mapToInt(StoredResource::getAmount)
            .sum();
    }

    public void useResources(GameData gameData, UUID allocatedBy) {
        gameData.getStoredResources()
            .getByAllocatedBy(allocatedBy)
            .forEach(storedResource -> gameData.getStoredResources().remove(storedResource));
    }
}
