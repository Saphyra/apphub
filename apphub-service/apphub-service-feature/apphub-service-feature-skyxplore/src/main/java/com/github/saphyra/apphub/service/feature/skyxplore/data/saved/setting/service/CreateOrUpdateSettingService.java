package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.service;

import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingType;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.Setting;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateOrUpdateSettingService {
    private final SettingValidator settingValidator;
    private final GameCache gameCache;
    private final SettingDao settingDao;
    private final SettingFactory settingFactory;
    private final ObjectMapper objectMapper;

    public void createOrUpdate(UUID userId, SettingModel request) {
        settingValidator.validate(request);

        UUID gameId = gameCache.findByUserIdValidated(userId)
            .getGameId();

        Setting setting = getOrCreate(gameId, userId, request.getType(), request.getLocation());

        setting.setData(objectMapper.writeValueAsString(request.getData()));

        settingDao.save(setting);
    }

    private Setting getOrCreate(UUID gameId, UUID userId, SettingType type, UUID location) {
        return settingDao.findByUserIdAndGameIdAndTypeAndLocation(userId, gameId, type, location)
            .orElseGet(() -> settingFactory.create(gameId, userId, type, location));
    }
}
