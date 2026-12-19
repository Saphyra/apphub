package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.reserved_storage.ReservedStorage;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.reserved_storage.ReservedStorages;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResource;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResources;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class AllocationRemovalServiceTest {
    private static final UUID EXTERNAL_REFERENCE = UUID.randomUUID();

    @InjectMocks
    private AllocationRemovalService underTest;

    @Mock
    private GameData gameData;

    @Mock
    private StoredResources storedResources;

    @Mock
    private ReservedStorages reservedStorages;

    @Mock
    private ReservedStorage reservedStorage;

    @Mock
    private StoredResource storedResource;

    @Test
    void removeAllocationsAndReservations() {
        given(gameData.getStoredResources()).willReturn(storedResources);
        given(gameData.getReservedStorages()).willReturn(reservedStorages);
        given(storedResources.getByAllocatedBy(EXTERNAL_REFERENCE)).willReturn(List.of(storedResource));
        given(reservedStorages.getByExternalReference(EXTERNAL_REFERENCE)).willReturn(List.of(reservedStorage));

        underTest.removeAllocationsAndReservations( gameData, EXTERNAL_REFERENCE);

        then(storedResource).should().setAllocatedBy(null);
        then(reservedStorages).should().remove(reservedStorage);
    }
}