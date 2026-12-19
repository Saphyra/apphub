package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.reserved_storage.ReservedStorages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AllocationRemovalService {
    public void removeAllocationsAndReservations(GameData gameData, UUID externalReference) {
        log.info("Removing allocatedResources and ReservedStorages for externalReference {}", externalReference);
        gameData.getStoredResources()
            .getByAllocatedBy(externalReference)
            .forEach(storedResource -> {
                storedResource.setAllocatedBy(null);
            });

        ReservedStorages reservedStorages = gameData.getReservedStorages();
        reservedStorages.getByExternalReference(externalReference)
            .stream()
            .peek(reservedStorage -> log.info("Deleting {}", reservedStorage))
            .forEach(reservedStorages::remove);
    }
}
