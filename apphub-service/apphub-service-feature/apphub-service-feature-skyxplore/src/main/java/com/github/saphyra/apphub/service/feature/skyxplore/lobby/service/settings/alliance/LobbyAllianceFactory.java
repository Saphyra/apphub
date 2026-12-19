package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.settings.alliance;

import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyAlliance;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
class LobbyAllianceFactory {
    private final IdGenerator idGenerator;

    LobbyAlliance create(int currentNumberOfAlliances) {
        return LobbyAlliance.builder()
            .allianceId(idGenerator.randomUuid())
            .allianceName(String.valueOf(currentNumberOfAlliances + 1))
            .build();
    }
}
