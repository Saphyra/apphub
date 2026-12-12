package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.active_friend;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.ActiveFriendResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyInvitationWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.SkyXploreCharacter;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.Friendship;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.FriendshipDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyType;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class ActiveFriendsServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID FRIEND_ID_1 = UUID.randomUUID();
    private static final UUID FRIEND_ID_2 = UUID.randomUUID();
    private static final String FRIEND_NAME = "friend-name";

    @Mock
    private FriendshipDao friendshipDao;

    @Mock
    private LobbyDao lobbyDao;

    @Mock
    private SkyXploreLobbyInvitationWebSocketHandler invitationWebSocketHandler;

    @Mock
    private CharacterDao characterDao;

    @InjectMocks
    private ActiveFriendsService underTest;

    @Mock
    private AccessToken accessToken;

    @Mock
    private Lobby lobby;

    @Test
    public void getActiveFriends_newGame() {
        given(lobbyDao.findByUserIdValidated(USER_ID)).willReturn(lobby);
        given(lobby.getType()).willReturn(LobbyType.NEW_GAME);

        Friendship activeFriend = new Friendship(UUID.randomUUID(), USER_ID, FRIEND_ID_1);
        Friendship inactiveFriend = new Friendship(UUID.randomUUID(), USER_ID, FRIEND_ID_2);
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(Arrays.asList(activeFriend, inactiveFriend));
        given(invitationWebSocketHandler.isConnected(FRIEND_ID_1)).willReturn(true);
        given(characterDao.findByIdValidated(FRIEND_ID_1)).willReturn(new SkyXploreCharacter(FRIEND_ID_1, FRIEND_NAME));

        List<ActiveFriendResponse> result = underTest.getActiveFriends(USER_ID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFriendId()).isEqualTo(FRIEND_ID_1);
        assertThat(result.get(0).getFriendName()).isEqualTo(FRIEND_NAME);
    }

    @Test
    public void getActiveFriends_loadGame() {
        given(lobbyDao.findByUserIdValidated(USER_ID)).willReturn(lobby);
        given(lobby.getType()).willReturn(LobbyType.LOAD_GAME);
        given(lobby.getExpectedPlayers()).willReturn(List.of(FRIEND_ID_1));

        Friendship activeFriend = new Friendship(UUID.randomUUID(), USER_ID, FRIEND_ID_1);
        Friendship inactiveFriend = new Friendship(UUID.randomUUID(), USER_ID, FRIEND_ID_2);
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(Arrays.asList(activeFriend, inactiveFriend));
        given(invitationWebSocketHandler.isConnected(FRIEND_ID_1)).willReturn(true);
        given(invitationWebSocketHandler.isConnected(FRIEND_ID_2)).willReturn(true);
        given(characterDao.findByIdValidated(FRIEND_ID_1)).willReturn(new SkyXploreCharacter(FRIEND_ID_1, FRIEND_NAME));

        List<ActiveFriendResponse> result = underTest.getActiveFriends(USER_ID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFriendId()).isEqualTo(FRIEND_ID_1);
        assertThat(result.get(0).getFriendName()).isEqualTo(FRIEND_NAME);
    }
}