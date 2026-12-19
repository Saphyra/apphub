package com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.resource;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.ConstructionRequirements;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.GameDataItem;
import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.StorageType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ResourceData extends GameDataItem {
    private StorageType storageType;
    @Deprecated(forRemoval = true)
    private Integer maxProductionBatchSize;
    private ConstructionRequirements constructionRequirements;
}
