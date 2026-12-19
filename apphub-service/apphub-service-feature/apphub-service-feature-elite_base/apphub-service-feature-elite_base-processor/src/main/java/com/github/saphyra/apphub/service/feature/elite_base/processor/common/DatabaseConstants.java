package com.github.saphyra.apphub.service.feature.elite_base.processor.common;

public class DatabaseConstants {
    public static final String SCHEMA = "elite_base";

    public static final String TABLE_STAR_SYSTEM = "star_system";
    public static final String TABLE_STAR_SYSTEM_DATA = "star_system_data";
    @Deprecated
    public static final String TABLE_STATION = "station";
    public static final String TABLE_STATION_V2 = "station_v2";
    @Deprecated
    public static final String TABLE_STATION_SERVICE = "station_service";
    @Deprecated
    public static final String TABLE_STATION_ECONOMY = "station_economy";
    public static final String TABLE_STATION_SERVICE_V2 = "station_service_v2";
    public static final String TABLE_STATION_ECONOMY_V2 = "station_economy_v2";
    @Deprecated
    public static final String TABLE_BODY_V2 = "body_v2";
    public static final String TABLE_BODY_V3 = "body_v3";
    public static final String TABLE_MATERIAL_TRADER_OVERRIDE = "material_trader_override";
    @Deprecated
    public static final String TABLE_BODY_DATA = "body_data";
    public static final String TABLE_BODY_DATA_V2 = "body_data_v2";
    @Deprecated
    public static final String TABLE_BODY_MATERIAL = "body_material";
    public static final String TABLE_BODY_MATERIAL_V2 = "body_material_v2";
    @Deprecated
    public static final String TABLE_BODY_RING = "body_ring";
    public static final String TABLE_BODY_RING_V2 = "body_ring_v2";
    public static final String TABLE_FLEET_CARRIER_V2 = "fleet_carrier_v2";
    @Deprecated
    public static final String TABLE_LAST_UPDATE_V2 = "last_update_v2";
    public static final String TABLE_LAST_UPDATE_V3 = "last_update_v3";
    public static final String TABLE_MINOR_FACTION = "minor_faction";
    public static final String TABLE_MINOR_FACTION_STATE_V2 = "minor_faction_state_v2";
    public static final String TABLE_STAR_SYSTEM_MINOR_FACTION_MAPPING_V2 = "star_system_minor_faction_mapping_v2";
    public static final String TABLE_MINOR_FACTION_CONFLICT_V2 = "minor_faction_conflict_v2";
    @Deprecated
    public static final String TABLE_CONFLICTING_MINOR_FACTION = "conflicting_minor_faction";
    public static final String TABLE_CONFLICTING_MINOR_FACTION_V2 = "conflicting_minor_faction_v2";
    public static final String TABLE_STAR_SYSTEM_POWER_MAPPING_V2 = "star_system_power_mapping_v2";
    public static final String TABLE_POWERPLAY_CONFLICT_V2 = "powerplay_conflict_v2";
    public static final String TABLE_ITEM_TYPE = "item_type";
    @Deprecated
    public static final String TABLE_ITEM_COMMODITY = "item_commodity";
    public static final String TABLE_ITEM_COMMODITY_V2 = "item_commodity_v2";
    @Deprecated
    public static final String TABLE_ITEM_FC_MATERIAL = "item_fc_material";
    public static final String TABLE_ITEM_FC_MATERIAL_V2 = "item_fc_material_v2";
    @Deprecated
    public static final String TABLE_ITEM_EQUIPMENT = "item_equipment";
    public static final String TABLE_ITEM_EQUIPMENT_V2 = "item_equipment_v2";
    @Deprecated
    public static final String TABLE_ITEM_SPACESHIP = "item_spaceship";
    public static final String TABLE_ITEM_SPACESHIP_V2 = "item_spaceship_v2";
    public static final String TABLE_COMMODITY_AVERAGE_PRICE = "commodity_average_price";
    @Deprecated
    public static final String TABLE_SETTLEMENT = "settlement";
    public static final String TABLE_SETTLEMENT_V2 = "settlement_v2";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_STAR_SYSTEM_ID = "star_system_id";
    public static final String COLUMN_MINOR_FACTION_ID = "minor_faction_id";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_STATE = "state";
    public static final String COLUMN_TREND = "trend";
    public static final String COLUMN_WAR_TYPE = "war_type";
    public static final String COLUMN_CARRIER_ID = "carrier_id";
    public static final String COLUMN_DOCKING_ACCESS = "docking_access";
    public static final String COLUMN_MARKET_ID = "market_id";
    public static final String COLUMN_LONGITUDE = "longitude";
    public static final String COLUMN_LATITUDE = "latitude";
    public static final String COLUMN_STAR_NAME = "star_name";
    public static final String COLUMN_X_POS = "x_pos";
    public static final String COLUMN_Y_POS = "y_pos";
    public static final String COLUMN_Z_POS = "z_pos";
    public static final String COLUMN_STATION_ID = "station_id";
    public static final String COLUMN_STATION_NAME = "station_name";
    public static final String COLUMN_BODY_NAME = "body_name";
    public static final String COLUMN_DISTANCE_FROM_STAR = "distance_from_star";
    public static final String COLUMN_DISTANCE_FROM_REFERENCE = "distance_from_reference";
    public static final String COLUMN_BODY_ID = "body_id";
    public static final String COLUMN_SETTLEMENT_NAME = "settlement_name";
    public static final String COLUMN_MATERIAL = "material";
    public static final String COLUMN_PERCENT = "percent";
    public static final String COLUMN_SERVICE = "service";
    public static final String COLUMN_ECONOMY = "economy";
    public static final String COLUMN_PROPORTION = "proportion";
    public static final String COLUMN_MATERIAL_TYPE = "material_type";
    public static final String COLUMN_VERIFIED = "verified";
    public static final String COLUMN_EXTERNAL_REFERENCE = "external_reference";
    public static final String COLUMN_FLEET_CARRIER_ID = "fleet_carrier_id";
    public static final String COLUMN_ITEM_NAME = "item_name";
    public static final String COLUMN_LAST_UPDATE = "last_update";
    public static final String COLUMN_COMMODITY_NAME = "commodity_name";
    public static final String COLUMN_POWER = "power";
    public static final String COLUMN_CONFLICT_PROGRESS = "conflict_progress";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_OBJECT_TYPE = "object_type";
    public static final String COLUMN_LOCATION_TYPE = "location_type";
    public static final String COLUMN_SELL_PRICE = "sell_price";
    public static final String COLUMN_BUY_PRICE = "buy_price";
    public static final String COLUMN_STOCK = "stock";
    public static final String COLUMN_DEMAND = "demand";
    public static final String COLUMN_POWERPLAY_STATE = "powerplay_state";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_INNER_RADIUS = "inner_radius";
    public static final String COLUMN_OUTER_RADIUS = "outer_radius";
    public static final String COLUMN_MASS = "mass";
    public static final String COLUMN_CONFLICT_ID = "conflict_id";
    public static final String COLUMN_WON_DAYS = "won_days";
    public static final String COLUMN_STAKE = "stake";
    public static final String COLUMN_ALLEGIANCE = "allegiance";
    public static final String COLUMN_CONTROLLING_FACTION_ID = "controlling_faction_id";
}
