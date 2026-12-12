package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.settings;

import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreGameSettings;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class EditSettingsService {
    private final LobbyDao lobbyDao;
    private final SkyXploreGameSettingsValidator settingsValidator;
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    void editSettings(UUID userId, SkyXploreGameSettings settings) {
        settingsValidator.validate(settings);

        Lobby lobby = lobbyDao.findByHostValidated(userId);

        lobby.setSettings(settings);

        lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_SETTINGS_MODIFIED, settings);
    }
}
