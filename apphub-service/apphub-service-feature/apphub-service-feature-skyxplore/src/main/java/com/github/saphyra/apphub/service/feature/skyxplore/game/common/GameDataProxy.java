package com.github.saphyra.apphub.service.feature.skyxplore.game.common;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameItem;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameItemType;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.PlayerModel;
import com.github.saphyra.apphub.lib.common_domain.BiWrapper;

import java.util.List;
import java.util.UUID;

//TODO placeholder until save system is reworked
public interface GameDataProxy {
    void saveItems(List<GameItem> gameItems);

    void deleteItems(List<BiWrapper<UUID, GameItemType>> biWrappers);

    GameModel getGameModel(UUID gameId);

    void saveItem(PlayerModel model);

    <Model extends GameItem> List<Model> loadPageForGame(UUID gameId, int currentPage, GameItemType gameItemType, Class<Model[]> arrayClass);

    void loadGame(GameModel game, List<UUID> players);
}
