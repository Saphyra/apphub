package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.generation.factory.data.filler.surface;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SurfaceType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.SurfaceProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.SurfaceTypeSpawnDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class DefaultSurfaceTypeListProviderTest {
    @Mock
    private GameProperties properties;

    @Mock
    private SurfaceProperties surfaceProperties;

    @Mock
    private SurfaceTypeSpawnDetails spawnDetails;

    @Test
    public void generateSurfaceTypeList() {
        given(properties.getSurface()).willReturn(surfaceProperties);
        given(surfaceProperties.getSpawnDetails()).willReturn(Arrays.asList(spawnDetails));

        given(spawnDetails.getSurfaceName()).willReturn(SurfaceType.DESERT.name());
        given(spawnDetails.getSpawnRate()).willReturn(2);

        DefaultSurfaceTypeListProvider underTest = new DefaultSurfaceTypeListProvider(properties);

        assertThat(underTest.getSurfaceTypes()).containsExactly(SurfaceType.DESERT, SurfaceType.DESERT);
    }
}