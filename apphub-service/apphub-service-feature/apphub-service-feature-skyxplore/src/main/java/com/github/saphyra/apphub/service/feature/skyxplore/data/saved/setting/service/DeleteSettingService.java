package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.service;

import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingIdentifier;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeleteSettingService {
    private final GameCache gameCache;
    private final SettingDao settingDao;

    public void delete(UUID userId, SettingIdentifier request) {
        UUID gameId = gameCache.findByUserIdValidated(userId)
            .getGameId();

        settingDao.findByUserIdAndGameIdAndTypeAndLocation(userId, gameId, request.getType(), request.getLocation())
            .ifPresentOrElse(
                settingDao::delete,
                () -> {
                    throw ExceptionFactory.notLoggedException(HttpStatus.NOT_FOUND, ErrorCode.DATA_NOT_FOUND, "Setting not found for identifier " + request);
                }
            );
    }
}
