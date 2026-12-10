package com.github.saphyra.apphub.service.feature.elite_base.processor.dao.station;

import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.Allegiance;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.EconomyEnum;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.StationType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class StationFactoryTest {
    private static final UUID STATION_ID = UUID.randomUUID();
    private static final UUID STAR_SYSTEM_ID = UUID.randomUUID();
    private static final UUID BODY_ID = UUID.randomUUID();
    private static final UUID CONTROLLING_FACTION_ID = UUID.randomUUID();
    private static final String STATION_NAME = "station-name";
    private static final Long MARKET_ID = 34L;

    @Mock
    private IdGenerator idGenerator;

    @InjectMocks
    private StationFactory underTest;

    @Test
    void create() {
        given(idGenerator.randomUuid()).willReturn(STATION_ID);

        assertThat(underTest.create(
            STAR_SYSTEM_ID,
            BODY_ID,
            STATION_NAME,
            StationType.SURFACE_STATION,
            MARKET_ID,
            Allegiance.ALLIANCE,
            EconomyEnum.AGRICULTURE,
            CONTROLLING_FACTION_ID
        ))
            .returns(STATION_ID, Station::getId)
            .returns(STAR_SYSTEM_ID, Station::getStarSystemId)
            .returns(BODY_ID, Station::getBodyId)
            .returns(STATION_NAME, Station::getStationName)
            .returns(StationType.SURFACE_STATION, Station::getType)
            .returns(MARKET_ID, Station::getMarketId)
            .returns(Allegiance.ALLIANCE, Station::getAllegiance)
            .returns(EconomyEnum.AGRICULTURE, Station::getEconomy)
            .returns(CONTROLLING_FACTION_ID, Station::getControllingFactionId);
    }
}