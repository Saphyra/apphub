package com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.processor;

import com.github.saphyra.apphub.api.feature.elite_base.message.EdMessage;
import com.github.saphyra.apphub.lib.monitoring.core.MetricRegistry;
import com.github.saphyra.apphub.lib.monitoring.instrument.MetricMapper;
import com.github.saphyra.apphub.lib.monitoring.instrument.MonitoringInstruments;
import com.github.saphyra.apphub.service.feature.elite_base.processor.common.MessageProcessingDelayedException;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.ObjectType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.item.ItemLocationType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.star_system.StarSystem;
import com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.saver.CommoditySaver;
import com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.saver.StarSystemSaver;
import com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.structure.commodity.CommodityMessage;
import com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.structure.commodity.EdCommodity;
import com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.util.StationSaveResult;
import com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.util.StationSaverUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class CommodityMessageProcessorTest {
    private static final String MESSAGE = "message";
    private static final LocalDateTime TIMESTAMP = LocalDateTime.now();
    private static final String SYSTEM_NAME = "system-name";
    private static final UUID STAR_SYSTEM_ID = UUID.randomUUID();
    private static final String STATION_TYPE = "station-type";
    private static final Long MARKET_ID = 324L;
    private static final String STATION_NAME = "station-name";
    private static final String DOCKING_ACCESS = "docking-access";
    private static final UUID EXTERNAL_REFERENCE = UUID.randomUUID();

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private StarSystemSaver starSystemSaver;

    @Mock
    private CommoditySaver commoditySaver;

    @Mock
    private StationSaverUtil stationSaverUtil;

    @Spy
    private final MonitoringInstruments monitoringInstruments = new MonitoringInstruments(mock(MetricMapper.class), mock(MetricRegistry.class));

    @InjectMocks
    private CommodityMessageProcessor underTest;

    @Mock
    private EdMessage edMessage;

    @Mock
    private StarSystem starSystem;

    @Mock
    private EdCommodity edCommodity;

    @Test
    void canProcess() {
        given(edMessage.getSchemaRef()).willReturn(SchemaRefs.COMMODITY);

        assertThat(underTest.canProcess(edMessage)).isTrue();
    }

    @Test
    void processMessage_unknownCommodityLocation() {
        CommodityMessage commodityMessage = CommodityMessage.builder()
            .timestamp(TIMESTAMP)
            .systemName(SYSTEM_NAME)
            .stationType(STATION_TYPE)
            .marketId(MARKET_ID)
            .stationName(STATION_NAME)
            .carrierDockingAccess(DOCKING_ACCESS)
            .build();

        given(edMessage.getMessage()).willReturn(MESSAGE);
        given(objectMapper.readValue(MESSAGE, CommodityMessage.class)).willReturn(commodityMessage);
        given(starSystemSaver.save(TIMESTAMP, SYSTEM_NAME)).willReturn(starSystem);
        given(starSystem.getId()).willReturn(STAR_SYSTEM_ID);
        given(stationSaverUtil.saveStationOrFleetCarrier(
            TIMESTAMP,
            STAR_SYSTEM_ID,
            null,
            STATION_TYPE,
            MARKET_ID,
            STATION_NAME,
            null,
            null,
            null,
            null,
            DOCKING_ACCESS,
            null
        ))
            .willReturn(StationSaveResult.builder().locationType(ItemLocationType.UNKNOWN).build());

        assertThat(catchThrowable(() -> underTest.processMessage(edMessage))).isInstanceOf(MessageProcessingDelayedException.class);
    }

    @Test
    void processMessage() {
        EdCommodity[] commodities = new EdCommodity[]{edCommodity};

        CommodityMessage commodityMessage = CommodityMessage.builder()
            .timestamp(TIMESTAMP)
            .systemName(SYSTEM_NAME)
            .stationType(STATION_TYPE)
            .marketId(MARKET_ID)
            .stationName(STATION_NAME)
            .carrierDockingAccess(DOCKING_ACCESS)
            .commodities(commodities)
            .build();

        given(edMessage.getMessage()).willReturn(MESSAGE);
        given(objectMapper.readValue(MESSAGE, CommodityMessage.class)).willReturn(commodityMessage);
        given(starSystemSaver.save(TIMESTAMP, SYSTEM_NAME)).willReturn(starSystem);
        given(starSystem.getId()).willReturn(STAR_SYSTEM_ID);
        given(stationSaverUtil.saveStationOrFleetCarrier(
            TIMESTAMP,
            STAR_SYSTEM_ID,
            null,
            STATION_TYPE,
            MARKET_ID,
            STATION_NAME,
            null,
            null,
            null,
            null,
            DOCKING_ACCESS,
            null
        ))
            .willReturn(StationSaveResult.builder().locationType(ItemLocationType.STATION).externalReference(EXTERNAL_REFERENCE).build());

        underTest.processMessage(edMessage);

        then(commoditySaver).should().saveAll(TIMESTAMP, ObjectType.STATION_COMMODITY, ItemLocationType.STATION, EXTERNAL_REFERENCE, MARKET_ID, commodities, STAR_SYSTEM_ID);
    }
}