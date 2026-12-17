package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.coordinate;

import com.github.saphyra.apphub.lib.geometry.Coordinate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
@Jacksonized
public class ReferredCoordinate {
    private final UUID referredCoordinateId;
    private final UUID referenceId;
    private Coordinate coordinate;
    private Integer order;
}
