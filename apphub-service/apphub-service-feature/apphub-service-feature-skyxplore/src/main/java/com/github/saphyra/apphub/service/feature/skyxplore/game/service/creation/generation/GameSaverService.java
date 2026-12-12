package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.generation;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameItem;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameDataProxy;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameModelConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
class GameSaverService {
    private final GameModelConverter converter;
    private final GameDataProxy gameDataProxy;

    void save(Game game) {
        try {
            List<GameItem> items = converter.convertDeep(game);
            log.info("Number of gameItems to save: {}", items.size());
            gameDataProxy.saveItems(items);
        } catch (Exception e) {
            log.error("Exception", e);
            throw e;
        }
    }
}
