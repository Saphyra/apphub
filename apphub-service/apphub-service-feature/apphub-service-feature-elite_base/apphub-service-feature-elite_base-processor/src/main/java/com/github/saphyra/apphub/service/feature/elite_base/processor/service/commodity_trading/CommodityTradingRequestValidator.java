package com.github.saphyra.apphub.service.feature.elite_base.processor.service.commodity_trading;

import com.github.saphyra.apphub.api.feature.elite_base.model.commodity_trading.CommodityTradingRequest;
import com.github.saphyra.apphub.lib.common_util.ValidationUtil;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.item.type.ItemType;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.item.type.ItemTypeDao;
import com.github.saphyra.apphub.service.feature.elite_base.processor.dao.star_system.star_system_data.PowerplayState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static java.util.Objects.nonNull;

@Component
@RequiredArgsConstructor
@Slf4j
class CommodityTradingRequestValidator {
    private final ItemTypeDao itemTypeDao;

    void validate(CommodityTradingRequest request) {
        ValidationUtil.notNull(request.getTradeMode(), "tradeMode");
        ValidationUtil.notNull(request.getReferenceStarId(), "referenceStarId");
        ValidationUtil.contains(request.getItemName(), itemTypeDao.getItemNames(ItemType.TRADING_TYPES), "commodity");
        ValidationUtil.notNull(request.getMaxStarSystemDistance(), "maxStarSystemDistance");
        ValidationUtil.notNull(request.getMaxStationDistance(), "maxStationDistance");
        ValidationUtil.notNull(request.getIncludeUnknownStationDistance(), "includeUnknownStationDistance");
        ValidationUtil.notNull(request.getIncludeUnknownLandingPad(), "includeUnknownLandingPad");
        ValidationUtil.notNull(request.getMaxTimeSinceLastUpdated(), "maxTimeSinceLastUpdated");
        ValidationUtil.notNull(request.getIncludeSurfaceStations(), "includeSurfaceStations");
        ValidationUtil.notNull(request.getIncludeFleetCarriers(), "includeFleetCarriers");
        ValidationUtil.atLeast(request.getMinPrice(), 1, "minPrice");
        ValidationUtil.atLeast(request.getMaxPrice(), request.getMinPrice(), "maxPrice");
        ValidationUtil.notNull(request.getOrderBy(), "orderBy");
        ValidationUtil.notNull(request.getOrder(), "order");
        ValidationUtil.atLeast(request.getOffset(), 0, "offset");

        ValidationUtil.notNull(request.getControllingPowers(), "controllingPowers");
        if (!request.getControllingPowers().isEmpty()) {
            ValidationUtil.notNull(request.getControllingPowerRelation(), "controllingPowerRelation");
        }

        ValidationUtil.notNull(request.getPowers(), "powers");
        if (!request.getPowers().isEmpty()) {
            ValidationUtil.notNull(request.getPowersRelation(), "powersRelation");
        }

        if (nonNull(request.getPowerplayState())) {
            ValidationUtil.convertToEnumChecked(request.getPowerplayState(), PowerplayState::valueOf, "powerplayState");
        }

        ValidationUtil.notNull(request.getMinTradeAmount(), "minTradeAmount");
    }
}
