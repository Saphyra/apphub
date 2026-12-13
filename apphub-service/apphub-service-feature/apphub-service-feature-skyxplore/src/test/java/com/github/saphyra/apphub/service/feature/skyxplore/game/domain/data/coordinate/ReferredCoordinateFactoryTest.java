package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.coordinate;

import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.geometry.Coordinate;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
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
class ReferredCoordinateFactoryTest {
    private static final UUID REFERRED_COORDINATE_ID = UUID.randomUUID();
    private static final UUID REFERENCE_ID = UUID.randomUUID();
    private static final Integer ORDER = 42;

    @Mock
    private IdGenerator idGenerator;

    @InjectMocks
    private ReferredCoordinateFactory underTest;

    @Mock
    private Coordinate coordinate;

    @Mock
    private GameData gameData;

    @Mock
    private Coordinates coordinates;

    @Test
    void create() {
        given(idGenerator.randomUuid()).willReturn(REFERRED_COORDINATE_ID);

        ReferredCoordinate result = underTest.create(REFERENCE_ID, coordinate);

        assertThat(result.getReferredCoordinateId()).isEqualTo(REFERRED_COORDINATE_ID);
        assertThat(result.getReferenceId()).isEqualTo(REFERENCE_ID);
        assertThat(result.getCoordinate()).isEqualTo(coordinate);
        assertThat(result.isExisting()).isFalse();
    }

    @Test
    void save() {
        given(idGenerator.randomUuid()).willReturn(REFERRED_COORDINATE_ID);
        given(gameData.getCoordinates()).willReturn(coordinates);

        ReferredCoordinate result = underTest.save(gameData, REFERENCE_ID, coordinate, ORDER);

        assertThat(result.getReferredCoordinateId()).isEqualTo(REFERRED_COORDINATE_ID);
        assertThat(result.getReferenceId()).isEqualTo(REFERENCE_ID);
        assertThat(result.getCoordinate()).isEqualTo(coordinate);
        assertThat(result.getOrder()).isEqualTo(ORDER);
        assertThat(result.isExisting()).isFalse();

        then(coordinates).should().add(result);
    }
}