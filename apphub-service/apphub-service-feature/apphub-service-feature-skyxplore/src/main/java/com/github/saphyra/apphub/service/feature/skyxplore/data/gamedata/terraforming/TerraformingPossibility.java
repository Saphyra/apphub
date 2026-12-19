package com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.terraforming;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.ConstructionRequirements;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SurfaceType;
import lombok.Data;

@Data
public class TerraformingPossibility {
    private SurfaceType surfaceType;
    private ConstructionRequirements constructionRequirements;
}
