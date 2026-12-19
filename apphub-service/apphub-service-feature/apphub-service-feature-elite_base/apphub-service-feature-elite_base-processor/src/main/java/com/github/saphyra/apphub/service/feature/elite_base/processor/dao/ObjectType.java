package com.github.saphyra.apphub.service.feature.elite_base.processor.dao;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;

import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_BODY_ID;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_COMMODITY_NAME;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.COLUMN_ID;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_BODY_DATA_V2;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_BODY_V3;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_COMMODITY_AVERAGE_PRICE;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_FLEET_CARRIER_V2;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_MINOR_FACTION;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_SETTLEMENT_V2;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_STAR_SYSTEM;
import static com.github.saphyra.apphub.service.feature.elite_base.processor.common.DatabaseConstants.TABLE_STATION_V2;

@RequiredArgsConstructor
@Getter
public enum ObjectType {
    @Deprecated
    COMMODITY(null, null, 0),
    @Deprecated
    EQUIPMENT(null, null, 0),
    @Deprecated
    SPACESHIP(null, null, 0),
    STAR_SYSTEM(TABLE_STAR_SYSTEM, COLUMN_ID, 5),
    FLEET_CARRIER(TABLE_FLEET_CARRIER_V2, COLUMN_ID, 1),
    BODY(TABLE_BODY_V3, COLUMN_ID, 10),
    BODY_DATA(TABLE_BODY_DATA_V2, COLUMN_BODY_ID, 10),
    COMMODITY_AVERAGE_PRICE(TABLE_COMMODITY_AVERAGE_PRICE, COLUMN_COMMODITY_NAME, 1),
    MINOR_FACTION(TABLE_MINOR_FACTION, COLUMN_ID, 1),
    STATION(TABLE_STATION_V2, COLUMN_ID, 1),
    SETTLEMENT(TABLE_SETTLEMENT_V2, COLUMN_ID, 1),
    STATION_COMMODITY(TABLE_STATION_V2, COLUMN_ID, 1),
    FC_COMMODITY(TABLE_FLEET_CARRIER_V2, COLUMN_ID, 1),
    FC_MATERIAL(TABLE_FLEET_CARRIER_V2, COLUMN_ID, 1),
    STATION_EQUIPMENT(TABLE_STATION_V2, COLUMN_ID, 1),
    FC_EQUIPMENT(TABLE_FLEET_CARRIER_V2, COLUMN_ID, 1),
    STATION_SPACESHIP(TABLE_STATION_V2, COLUMN_ID, 1),
    FC_SPACESHIP(TABLE_FLEET_CARRIER_V2, COLUMN_ID, 1),
    ;

    public static final List<ObjectType> DEPRECATED_OBJECT_TYPES = List.of(COMMODITY, EQUIPMENT, SPACESHIP);
    public static final Map<ObjectType, List<ObjectType>> DEPRECATED_OBJECT_TYPE_MAPPING = Map.of(
        COMMODITY, List.of(STATION_COMMODITY, FC_COMMODITY),
        EQUIPMENT, List.of(STATION_EQUIPMENT, FC_EQUIPMENT),
        SPACESHIP, List.of(STATION_SPACESHIP, FC_SPACESHIP)
    );

    private final String referencedTable;
    private final String referencedColumn;
    private final int partitionSize;
}
