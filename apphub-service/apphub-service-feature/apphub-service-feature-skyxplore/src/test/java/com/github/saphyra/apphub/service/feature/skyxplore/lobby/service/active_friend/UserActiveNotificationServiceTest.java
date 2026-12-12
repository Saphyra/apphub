package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.active_friend;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.ActiveFriendResponse;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.SkyXploreCharacter;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.Friendship;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.FriendshipDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class UserActiveNotificationServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID FRIEND_ID = UUID.randomUUID();
    private static final String CHARACTER_NAME = "character-name";

    @Mock
    private ApplicationContextProxy applicationContextProxy;

    @Mock
    private SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    @Mock
    private LobbyDao lobbyDao;

    @Mock
    private FriendshipDao friendshipDao;

    @Mock
    private CharacterDao characterDao;

    @InjectMocks
    private UserActiveNotificationService underTest;

    @Mock
    private Lobby lobby;

    @BeforeEach
    void setUpRecipients() {
        // Mock the DAO to return a friendship list containing one friend
        Friendship activeFriend = new Friendship(UUID.randomUUID(), USER_ID, FRIEND_ID);
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(List.of(activeFriend));

        // Mock lobby presence for the friend
        given(applicationContextProxy.getBean(LobbyDao.class)).willReturn(lobbyDao);
        given(lobbyDao.findByUserId(FRIEND_ID)).willReturn(Optional.of(lobby));

        // Mock character lookup
        SkyXploreCharacter skyChar = new SkyXploreCharacter(FRIEND_ID, CHARACTER_NAME);
        given(characterDao.findByIdValidated(USER_ID)).willReturn(skyChar);
    }

    @Test
    void userOnline() {
        underTest.userOnline(USER_ID);

        then(lobbyWebSocketHandler)
            .should()
            .sendEvent(
                List.of(FRIEND_ID),
                WebSocketEvent.builder()
                    .eventName(WebSocketEventName.SKYXPLORE_LOBBY_USER_ONLINE)
                    .payload(ActiveFriendResponse.builder()
                        .friendId(USER_ID)
                        .friendName(CHARACTER_NAME)
                        .build())
                    .build());
    }

    @Test
    void userOffline() {
        underTest.userOffline(USER_ID);

        then(lobbyWebSocketHandler)
            .should()
            .sendEvent(
                List.of(FRIEND_ID),
                WebSocketEvent.builder()
                    .eventName(WebSocketEventName.SKYXPLORE_LOBBY_USER_OFFLINE)
                    .payload(ActiveFriendResponse.builder()
                        .friendId(USER_ID)
                        .friendName(CHARACTER_NAME)
                        .build())
                    .build());
    }
}