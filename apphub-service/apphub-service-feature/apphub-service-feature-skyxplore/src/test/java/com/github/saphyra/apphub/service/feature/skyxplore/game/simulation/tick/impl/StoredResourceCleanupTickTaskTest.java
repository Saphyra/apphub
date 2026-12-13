package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick.impl;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.convoy.Convoy;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.convoy.Convoys;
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

@ExtendWith(MockitoExtension.class)
class StoredResourceCleanupTickTaskTest {
    private static final UUID CONVOY_ID = UUID.randomUUID();

    @InjectMocks
    private StoredResourceCleanupTickTask underTest;

    @Mock
    private Game game;

    @Mock
    private Convoy convoy;

    @Mock
    private StoredResource allocatedStoredResource;

    @Mock
    private StoredResource convoyStoredResource;

    @Mock
    private StoredResource toDeleteStoredResource;

    @Mock
    private GameData gameData;

    @Test
    void getOrder() {
        assertThat(underTest.getOrder()).isEqualTo(TickTaskOrder.STORED_RESOURCE_CLEANUP);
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
        Convoys convoys = new Convoys();
        convoys.add(convoy);

        StoredResources storedResources = new StoredResources();
        storedResources.add(allocatedStoredResource);
        storedResources.add(convoyStoredResource);
        storedResources.add(toDeleteStoredResource);

        given(game.getData()).willReturn(gameData);
        given(gameData.getConvoys()).willReturn(convoys);
        given(gameData.getStoredResources()).willReturn(storedResources);

        given(convoy.getConvoyId()).willReturn(CONVOY_ID);
        given(convoyStoredResource.getContainerId()).willReturn(CONVOY_ID);
        given(allocatedStoredResource.getAllocatedBy()).willReturn(UUID.randomUUID());

        underTest.process(game);

        assertThat(storedResources)
            .hasSize(2)
            .doesNotContain(toDeleteStoredResource);
    }
}