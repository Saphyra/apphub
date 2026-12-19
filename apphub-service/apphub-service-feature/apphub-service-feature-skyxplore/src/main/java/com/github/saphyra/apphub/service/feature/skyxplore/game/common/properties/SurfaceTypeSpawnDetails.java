package com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties;

import lombok.Data;

@Data
public class SurfaceTypeSpawnDetails {
    private String surfaceName;
    private Integer spawnRate;
    private boolean optional = false;
}
