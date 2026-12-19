package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.player;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerStatus;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Invitation;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyPlayer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class LobbyPlayerToResponseConverter {
    private final CharacterDao characterDao;
    private final DateTimeUtil dateTimeUtil;

    public LobbyPlayerResponse convertPlayer(LobbyPlayer lobbyPlayer) {
        return LobbyPlayerResponse.builder()
            .userId(lobbyPlayer.getUserId())
            .status(lobbyPlayer.getStatus())
            .characterName(characterDao.findByIdValidated(lobbyPlayer.getUserId()).getName())
            .allianceId(lobbyPlayer.getAllianceId())
            .createdAt(dateTimeUtil.getCurrentTimeEpochMillis())
            .build();
    }

    public LobbyPlayerResponse convertInvitation(Invitation invitation) {
        UUID userId = invitation.getCharacterId();

        return LobbyPlayerResponse.builder()
            .userId(userId)
            .characterName(characterDao.findByIdValidated(userId).getName())
            .status(LobbyPlayerStatus.INVITED)
            .build();
    }
}
