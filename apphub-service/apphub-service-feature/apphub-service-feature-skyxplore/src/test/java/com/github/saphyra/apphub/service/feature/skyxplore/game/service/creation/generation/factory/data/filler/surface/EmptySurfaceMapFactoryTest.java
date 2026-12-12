package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.generation.factory.data.filler.surface;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SurfaceType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class EmptySurfaceMapFactoryTest {
    @InjectMocks
    private EmptySurfaceMapFactory underTest;

    @Test
    public void createEmptySurfaceMap() {
        SurfaceType[][] result = underTest.createEmptySurfaceMap(2);

        assertThat(result).hasNumberOfRows(2);
        assertThat(result[0]).hasSize(2);
        assertThat(result[1]).hasSize(2);
    }
}