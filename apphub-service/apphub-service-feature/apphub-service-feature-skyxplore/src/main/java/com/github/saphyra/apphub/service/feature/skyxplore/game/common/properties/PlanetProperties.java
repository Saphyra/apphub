package com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties;

import com.github.saphyra.apphub.lib.common_domain.Range;
import lombok.Data;

@Data
public class PlanetProperties {
    private Range<Double> orbitSpeed;
    private Integer defaultRawFoodAmount;
}
