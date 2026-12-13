package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick.impl;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResource;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.stored_resource.StoredResources;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick.TickTaskOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class StoredResourceMergerTickTaskTest {
    private static final String DATA_ID_1 = "data-id-1";
    private static final UUID ALLOCATED_BY = UUID.randomUUID();
    private static final UUID CONTAINER_ID = UUID.randomUUID();
    private static final Integer AMOUNT_1 = 23;
    private static final Integer AMOUNT_2 = 234;

    @InjectMocks
    private StoredResourceMergerTickTask underTest;

    @Mock
    private Game game;

    @Mock
    private GameData gameData;

    @Mock
    private StoredResource zeroAmountStoredResource;

    @Mock
    private StoredResource storedResource1;

    @Mock
    private StoredResource storedResource2;

    @Mock
    private StoredResource differentStoredResource;

    @Test
    void getOrder() {
        assertThat(underTest.getOrder()).isEqualTo(TickTaskOrder.STORED_RESOURCE_MERGER);
    }

    @Test
    void shouldProcess() {
        given(game.getTick()).willReturn(1000L);

        assertThat(underTest.shouldProcess(game)).isTrue();
    }

    @Test
    void shouldNotProcess() {
        given(game.getTick()).willReturn(999L);

        assertThat(underTest.shouldProcess(game)).isFalse();
    }

    @Test
    void process() {
        StoredResources storedResources = new StoredResources();
        storedResources.add(zeroAmountStoredResource);
        storedResources.add(storedResource1);
        storedResources.add(storedResource2);
        storedResources.add(differentStoredResource);

        given(game.getData()).willReturn(gameData);
        given(gameData.getStoredResources()).willReturn(storedResources);

        given(zeroAmountStoredResource.getAmount()).willReturn(0);

        given(storedResource1.getAmount()).willReturn(AMOUNT_1);
        given(storedResource1.getDataId()).willReturn(DATA_ID_1);
        given(storedResource1.getAllocatedBy()).willReturn(ALLOCATED_BY);
        given(storedResource1.getContainerId()).willReturn(CONTAINER_ID);

        given(storedResource2.getAmount()).willReturn(AMOUNT_2);
        given(storedResource2.getDataId()).willReturn(DATA_ID_1);
        given(storedResource2.getAllocatedBy()).willReturn(ALLOCATED_BY);
        given(storedResource2.getContainerId()).willReturn(CONTAINER_ID);

        underTest.process(game);

        then(storedResource1).should().increaseAmount(AMOUNT_2);

        assertThat(storedResources)
            .hasSize(3)
            .doesNotContain(storedResource2);

    }
}