package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.active_friend;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.ActiveFriendResponse;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.FriendshipDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserActiveNotificationService {
    private final ApplicationContextProxy applicationContextProxy;
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;
    private final CharacterDao characterDao;
    private final FriendshipDao friendshipDao;

    public void userOnline(UUID userId) {
        List<UUID> recipients = getRecipients(userId);
        if (!recipients.isEmpty()) {
            lobbyWebSocketHandler.sendEvent(recipients, createEvent(WebSocketEventName.SKYXPLORE_LOBBY_USER_ONLINE, userId));
        }
    }

    public void userOffline(UUID userId) {
        List<UUID> recipients = getRecipients(userId);
        if (!recipients.isEmpty()) {
            lobbyWebSocketHandler.sendEvent(recipients, createEvent(WebSocketEventName.SKYXPLORE_LOBBY_USER_OFFLINE, userId));
        }
    }

    private List<UUID> getRecipients(UUID userId) {
        return friendshipDao.getByFriendId(userId)
            .stream()
            .map(friendship -> friendship.getOtherId(userId))
            .filter(this::isInLobby)
            .collect(Collectors.toList());
    }

    private boolean isInLobby(UUID friendId) {
        return applicationContextProxy.getBean(LobbyDao.class)
            .findByUserId(friendId)
            .isPresent();
    }

    private WebSocketEvent createEvent(WebSocketEventName eventName, UUID friendId) {
        return WebSocketEvent.builder()
            .eventName(eventName)
            .payload(ActiveFriendResponse.builder()
                .friendId(friendId)
                .friendName(characterDao.findByIdValidated(friendId).getName())
                .build())
            .build();
    }
}
