package com.github.saphyra.apphub.service.feature.elite_base.processor.dao.station;

import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.Allegiance;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.EconomyEnum;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.StationType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class StationFactory {
    private final IdGenerator idGenerator;

    public Station create(
        UUID starSystemId,
        UUID bodyId,
        String stationName,
        StationType stationType,
        Long marketId,
        Allegiance allegiance,
        EconomyEnum economy,
        UUID controllingFactionId
    ) {
        UUID stationId = idGenerator.randomUuid();

        return Station.builder()
            .id(stationId)
            .starSystemId(starSystemId)
            .bodyId(bodyId)
            .stationName(stationName)
            .type(stationType)
            .marketId(marketId)
            .allegiance(allegiance)
            .economy(economy)
            .controllingFactionId(controllingFactionId)
            .build();
    }
}
