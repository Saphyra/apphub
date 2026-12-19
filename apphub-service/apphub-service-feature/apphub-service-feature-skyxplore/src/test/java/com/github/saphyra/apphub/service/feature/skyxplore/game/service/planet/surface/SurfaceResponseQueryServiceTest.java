package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.planet.overview.surface.SurfaceResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.Surface;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.SurfaceConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface.Surfaces;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class SurfaceResponseQueryServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID PLANET_ID = UUID.randomUUID();

    @Mock
    private SurfaceConverter surfaceConverter;

    @Mock
    private GameCache gameCache;

    @InjectMocks
    private SurfaceResponseQueryService underTest;

    @Mock
    private Game game;

    @Mock
    private GameData gameData;

    @Mock
    private Surface surface;

    @Mock
    private SurfaceResponse surfaceResponse;

    @Mock
    private Surfaces surfaces;

    @Test
    public void gameNotFound() {
        given(gameCache.findByUserId(USER_ID)).willReturn(Optional.empty());

        List<SurfaceResponse> result = underTest.getSurfaceOfPlanet(USER_ID, PLANET_ID);

        assertThat(result).isEmpty();
    }

    @Test
    public void getSurfaceOfPlanet() {
        given(gameCache.findByUserId(USER_ID)).willReturn(Optional.of(game));
        given(game.getData()).willReturn(gameData);
        given(gameData.getSurfaces()).willReturn(surfaces);
        given(surfaces.getByPlanetId(PLANET_ID)).willReturn(List.of(surface));

        given(surfaceConverter.toResponse(gameData, surface)).willReturn(surfaceResponse);

        List<SurfaceResponse> result = underTest.getSurfaceOfPlanet(USER_ID, PLANET_ID);

        assertThat(result).containsExactly(surfaceResponse);
    }
}