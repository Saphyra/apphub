package com.github.saphyra.apphub.service.feature.elite_base.processor.dao.item.type;

import java.util.List;

public enum ItemType {
    COMMODITY, FC_MATERIAL, EQUIPMENT, SPACESHIP;

    public static final List<ItemType> TRADING_TYPES = List.of(COMMODITY);
}
