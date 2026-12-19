package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResource;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResourceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class StoredResourceAggregator {
    private final StoredResourceFactory storedResourceFactory;

    /**
     * Collects the StoredResources into one item
     */
    List<StoredResource> aggregate(GameData gameData, Map<UUID, List<StoredResource>> availableResources) {
        return availableResources.values()
            .stream()
            .map(storedResources -> aggregate(gameData, storedResources))
            .toList();
    }

    public StoredResource aggregate(GameData gameData, List<StoredResource> storedResources) {
        if (storedResources.isEmpty()) {
            throw new IllegalStateException("StoredResources cannot be empty.");
        }

        if (storedResources.size() == 1) {
            return storedResources.getFirst();
        }

        int totalResources = storedResources.stream()
            .mapToInt(StoredResource::getAmount)
            .sum();

        gameData.getStoredResources()
            .removeAll(storedResources);

        StoredResource base = storedResources.getFirst();

        return storedResourceFactory.save(gameData, base.getLocation(), base.getDataId(), totalResources, base.getContainerId(), base.getContainerType());
    }
}
