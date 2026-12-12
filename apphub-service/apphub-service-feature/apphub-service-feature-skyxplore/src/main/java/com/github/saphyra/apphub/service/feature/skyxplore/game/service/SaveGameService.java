package com.github.saphyra.apphub.service.feature.skyxplore.game.service;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameModel;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameDataProxy;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameModelConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameProgressDiff;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SaveGameService {
    private final GameCache gameCache;
    private final GameDataProxy gameDataProxy;
    private final GameModelConverter gameModelConverter;
    private final DateTimeUtil dateTimeUtil;

    public void saveGame(UUID userId) {
        Game game = gameCache.findByUserIdValidated(userId);

        if (!game.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " is not a host of game " + game.getGameId());
        }

        game.getEventLoop()
            .processWithWait(() -> {
                game.setLastPlayed(dateTimeUtil.getCurrentDateTime());
                GameModel gameModel = gameModelConverter.convert(game);

                GameProgressDiff progressDiff = game.getProgressDiff();
                progressDiff.save(gameModel);
                progressDiff.process(gameDataProxy);
            })
            .getOrThrow();

        game.getData()
            .setExisting();
    }
}
