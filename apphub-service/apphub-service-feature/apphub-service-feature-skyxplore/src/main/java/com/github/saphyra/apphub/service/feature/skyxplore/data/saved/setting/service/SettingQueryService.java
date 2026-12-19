package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.service;

import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingIdentifier;
import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingModel;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.Setting;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
@Slf4j
public class SettingQueryService {
    private final SettingDao settingDao;
    private final GameCache gameCache;
    private final ObjectMapper objectMapper;

    public SettingModel getSetting(UUID userId, SettingIdentifier request) {
        UUID gameId = gameCache.findByUserIdValidated(userId)
            .getGameId();

        Setting setting = settingDao.findByUserIdAndGameIdAndTypeAndLocation(userId, gameId, request.getType(), request.getLocation())
            .orElseGet(() -> settingDao.findByUserIdAndGameIdAndTypeAndLocation(userId, gameId, request.getType(), null).orElse(null));

        if (!isNull(setting)) {
            return SettingModel.builder()
                .type(setting.getType())
                .location(setting.getLocation())
                .data(objectMapper.readValue(setting.getData(), Object.class))
                .build();
        }

        return null;
    }
}
