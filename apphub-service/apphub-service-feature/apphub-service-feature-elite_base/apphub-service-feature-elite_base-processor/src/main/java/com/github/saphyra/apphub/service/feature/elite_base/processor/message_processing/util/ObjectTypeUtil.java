package com.github.saphyra.apphub.service.feature.elite_base.processor.message_processing.util;

import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.ObjectType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.item.ItemLocationType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.item.type.ItemType;

public class ObjectTypeUtil {
    public static ObjectType getCommodityObjectType(ItemLocationType locationType) {
        return switch (locationType) {
            case STATION -> ObjectType.STATION_COMMODITY;
            case FLEET_CARRIER -> ObjectType.FC_COMMODITY;
            default -> throw new IllegalArgumentException("Unknown locationType " + locationType);
        };
    }

    public static ObjectType getSpaceshipObjectType(ItemLocationType locationType) {
        return switch (locationType) {
            case STATION -> ObjectType.STATION_SPACESHIP;
            case FLEET_CARRIER -> ObjectType.FC_SPACESHIP;
            default -> throw new IllegalArgumentException("Unknown locationType " + locationType);
        };
    }

    public static ObjectType getEquipmentObjectType(ItemLocationType locationType) {
        return switch (locationType) {
            case STATION -> ObjectType.STATION_EQUIPMENT;
            case FLEET_CARRIER -> ObjectType.FC_EQUIPMENT;
            default -> throw new IllegalArgumentException("Unknown locationType " + locationType);
        };
    }

    public static ItemType getItemType(ObjectType type) {
        return switch (type){
            case STATION_EQUIPMENT, FC_EQUIPMENT -> ItemType.EQUIPMENT;
            case STATION_SPACESHIP, FC_SPACESHIP -> ItemType.SPACESHIP;
            case STATION_COMMODITY, FC_COMMODITY -> ItemType.COMMODITY;
            case FC_MATERIAL -> ItemType.FC_MATERIAL;
            default -> throw new IllegalArgumentException("Unknown type " + type);
        };
    }
}
