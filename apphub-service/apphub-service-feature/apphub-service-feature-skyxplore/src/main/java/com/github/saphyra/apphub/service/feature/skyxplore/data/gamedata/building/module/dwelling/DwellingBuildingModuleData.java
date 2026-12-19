package com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.building.module.dwelling;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.building.module.BuildingModuleData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class DwellingBuildingModuleData extends BuildingModuleData {
    private Integer capacity;
    private Integer moraleRecovery;
}
