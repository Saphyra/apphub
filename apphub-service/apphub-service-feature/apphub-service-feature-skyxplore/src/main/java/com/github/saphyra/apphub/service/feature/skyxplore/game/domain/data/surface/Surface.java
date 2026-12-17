package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.surface;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SurfaceType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Jacksonized
public class Surface {
    private final UUID surfaceId;
    private final UUID planetId;
    private SurfaceType surfaceType;
}
