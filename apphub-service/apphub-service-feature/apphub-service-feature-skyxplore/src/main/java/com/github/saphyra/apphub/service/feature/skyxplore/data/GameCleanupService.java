package com.github.saphyra.apphub.service.feature.skyxplore.data;

import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.common.DeleteByGameIdDao;
import com.github.saphyra.apphub.service.feature.skyxplore.config.SkyXploreProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
@Slf4j
@Builder
public class GameCleanupService {
    private final DateTimeUtil dateTimeUtil;
    private final GameDao gameDao;
    private final SkyXploreProperties properties;
    private final List<DeleteByGameIdDao> deleteByGameIdDaos;

    @Transactional
    public void deleteMarkedGames() {
        LocalDateTime expirationDate = dateTimeUtil.getCurrentDateTime()
            .minusMinutes(properties.getGameDeletionExpirationMinutes());

        List<GameDto> gamesMarkedForDeletion = gameDao.getGamesMarkedForDeletion()
            .stream()
            .filter(gameModel -> isNull(gameModel.getMarkedForDeletionAt()) || gameModel.getMarkedForDeletionAt().isBefore(expirationDate))
            .toList();
        log.info("Found {} games marked for deletion", gamesMarkedForDeletion.size());

        gamesMarkedForDeletion
            .forEach(game -> deleteByGameIdDaos.forEach(dao -> dao.deleteByGameId(game.getGameId())));
    }
}
