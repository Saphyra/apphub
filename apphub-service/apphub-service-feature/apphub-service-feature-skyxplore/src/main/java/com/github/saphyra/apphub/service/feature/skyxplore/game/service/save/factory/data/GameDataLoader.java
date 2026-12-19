package com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.factory.data;

import com.github.saphyra.apphub.api.platform.storage.client.StorageClient;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.Alliance;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.AllianceDao;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.save.GameDataSerializer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameDataLoader {
    private final StorageClient storageClient;
    private final AccessTokenProvider accessTokenProvider;
    private final AllianceDao allianceDao;
    private final GameDataSerializer gameDataSerializer;

    public GameData load(Game game, UUID storedFileId) {
        byte[] saveFile = storageClient.downloadFile(storedFileId, accessTokenProvider.getAsString());

        GameData gameData = gameDataSerializer.deserialize(game, saveFile);

        Map<UUID, Alliance> alliances = allianceDao.getByGameId(gameData.getGameId())
            .stream()
            .collect(Collectors.toMap(Alliance::getAllianceId, alliance -> alliance));

        gameData.getAlliances().putAll(alliances);

        return gameData;
    }
}
