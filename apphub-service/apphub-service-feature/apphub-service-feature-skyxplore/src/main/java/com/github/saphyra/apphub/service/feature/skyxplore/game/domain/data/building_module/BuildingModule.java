package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.building_module;

import lombok.*;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Data
@Builder
@Jacksonized
public class BuildingModule {
    private final UUID buildingModuleId;
    private final UUID location;
    private final UUID constructionAreaId;
    private final String dataId;
}
