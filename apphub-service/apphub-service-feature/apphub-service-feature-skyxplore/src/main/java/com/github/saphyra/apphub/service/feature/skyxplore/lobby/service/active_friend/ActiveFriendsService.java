package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.active_friend;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.ActiveFriendResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyInvitationWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.FriendshipDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class ActiveFriendsService {
    private final FriendshipDao friendshipDao;
    private final LobbyDao lobbyDao;
    private final SkyXploreLobbyInvitationWebSocketHandler invitationWebSocketHandler;
    private final CharacterDao characterDao;

    public List<ActiveFriendResponse> getActiveFriends(UUID userId) {
        Lobby lobby = lobbyDao.findByUserIdValidated(userId);

        return friendshipDao.getByFriendId(userId)
            .stream()
            .filter(friendship -> invitationWebSocketHandler.isConnected(friendship.getOtherId(userId)))
            .filter(friendship -> LobbyType.NEW_GAME == lobby.getType() || lobby.getExpectedPlayers().contains(friendship.getOtherId(userId)))
            .map(friendship -> ActiveFriendResponse.builder()
                .friendName(characterDao.findByIdValidated(friendship.getOtherId(userId)).getName())
                .friendId(friendship.getOtherId(userId))
                .build()
            )
            .collect(Collectors.toList());
    }
}
