package com.github.saphyra.apphub.service.feature.skyxplore.game.service;

import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SaveGameService {
    private final GameCache gameCache;
    private final ObjectMapper objectMapper;
    private final GameDao gameDao;
    private final GameConverter gameConverter;

    public void save(UUID userId) {
        Game game = gameCache.findByUserIdValidated(userId);

        if (!game.getHost().equals(userId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, userId + " is not a host of game " + game.getGameId());
        }

        game.getEventLoop()
            .processWithWait(() -> save(game))
            .getOrThrow();

        game.getData()
            .setExisting();
    }

    public void save(Game game) {
        String json = objectMapper.writeValueAsString(game.getData());

        GameDto gameDto = gameConverter.toDto(game);
    }
}
