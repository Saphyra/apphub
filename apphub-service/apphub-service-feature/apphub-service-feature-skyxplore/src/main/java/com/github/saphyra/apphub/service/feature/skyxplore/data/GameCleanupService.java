package com.github.saphyra.apphub.service.feature.skyxplore.data;

import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.config.SkyXploreProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingDao;
import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
@Slf4j
@Builder
public class GameCleanupService {
    private final DateTimeUtil dateTimeUtil;
    private final GameDao gameDao;
    private final SkyXploreProperties properties;
    private final SettingDao settingDao;

    @Transactional
    public void deleteMarkedGames() {
        LocalDateTime expirationDate = dateTimeUtil.getCurrentDateTime()
            .minusMinutes(properties.getGameDeletionExpirationMinutes());

        gameDao.getGamesMarkedForDeletion()
            .stream()
            .filter(gameModel -> isNull(gameModel.getMarkedForDeletionAt()) || gameModel.getMarkedForDeletionAt().isBefore(expirationDate))
            .peek(gameModel -> settingDao.deleteByGameId(gameModel.getGameId()))
            .forEach(gameModel -> {
                //TODO process game deletion
            });
    }
}
