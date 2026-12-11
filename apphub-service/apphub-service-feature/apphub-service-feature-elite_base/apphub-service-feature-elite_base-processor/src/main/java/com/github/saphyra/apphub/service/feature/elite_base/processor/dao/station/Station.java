package com.github.saphyra.apphub.service.feature.elite_base.processor.dao.station;

import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.Allegiance;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.EconomyEnum;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.ItemLocationData;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.StationType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Data
@Builder
public class Station implements ItemLocationData {
    private final UUID id;
    private UUID starSystemId;
    private UUID bodyId;
    private String stationName;
    private StationType type;
    private Long marketId;
    private Allegiance allegiance;
    private EconomyEnum economy;
    private UUID controllingFactionId;

    @Override
    public String getName() {
        return stationName;
    }
}
