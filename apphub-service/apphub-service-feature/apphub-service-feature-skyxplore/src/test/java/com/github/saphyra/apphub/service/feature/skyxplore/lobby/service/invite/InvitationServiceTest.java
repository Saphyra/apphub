package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.invite;

import com.github.saphyra.apphub.api.feature.skyxplore.response.lobby.LobbyPlayerResponse;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.collection.CollectionUtils;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyInvitationWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.Friendship;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.FriendshipDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Invitation;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyType;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.player.LobbyPlayerToResponseConverter;
import com.github.saphyra.apphub.test.common.ExceptionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
public class InvitationServiceTest {
    private static final int FLOODING_LIMIT_SECONDS = 3124;
    private static final UUID FRIEND_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();
    private static final LocalDateTime CURRENT_DATE = LocalDateTime.now();
    private static final String PLAYER_NAME = "player-name";

    @Mock
    private LobbyDao lobbyDao;

    @Mock
    private InvitationFactory invitationFactory;

    @Mock
    private DateTimeUtil dateTimeUtil;

    @Mock
    private CharacterDao characterDao;

    @Mock
    private FriendshipDao friendshipDao;

    @Mock
    private SkyXploreLobbyInvitationWebSocketHandler invitationWebSocketHandler;

    @Mock
    private SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    @Mock
    private LobbyPlayerToResponseConverter lobbyPlayerToResponseConverter;

    private InvitationService underTest;

    @Mock
    private AccessToken accessToken;

    @Mock
    private Lobby lobby;

    @Mock
    private Invitation invitation;

    @Mock
    private Invitation newInvitation;

    @Mock
    private LobbyPlayerResponse lobbyPlayerResponse;

    @BeforeEach
    public void setUp() {
        underTest = InvitationService.builder()
            .lobbyDao(lobbyDao)
            .invitationFactory(invitationFactory)
            .dateTimeUtil(dateTimeUtil)
            .characterDao(characterDao)
            .invitationWebSocketHandler(invitationWebSocketHandler)
            .lobbyWebSocketHandler(lobbyWebSocketHandler)
            .friendshipDao(friendshipDao)
            .lobbyPlayerToResponseConverter(lobbyPlayerToResponseConverter)
            .floodingLimitSeconds(FLOODING_LIMIT_SECONDS)
            .build();
    }

    @Test
    public void notFriends() {
        // Create a friendship where the other party is not FRIEND_ID
        Friendship nonFriend = Friendship.builder()
                .friendshipId(UUID.randomUUID())
                .friend1(USER_ID)
                .friend2(UUID.randomUUID())
                .build();
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(List.of(nonFriend));


        Throwable ex = catchThrowable(() -> underTest.invite(USER_ID, FRIEND_ID));

        ExceptionValidator.validateNotLoggedException(ex, HttpStatus.PRECONDITION_FAILED, ErrorCode.GENERAL_ERROR);
    }

    @Test
    public void flooding() {
        // Create a friendship where the other party is FRIEND_ID
        Friendship friend = Friendship.builder()
                .friendshipId(UUID.randomUUID())
                .friend1(USER_ID)
                .friend2(FRIEND_ID)
                .build();
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(List.of(friend));
        given(lobbyDao.findByUserIdValidated(USER_ID)).willReturn(lobby);
        given(lobby.getInvitations()).willReturn(List.of(invitation));
        given(invitation.getCharacterId()).willReturn(FRIEND_ID);
        given(invitation.getInvitorId()).willReturn(USER_ID);
        given(invitation.getInvitationTime()).willReturn(CURRENT_DATE);
        given(dateTimeUtil.getCurrentDateTime()).willReturn(CURRENT_DATE);

        Throwable ex = catchThrowable(() -> underTest.invite(USER_ID, FRIEND_ID));

        ExceptionValidator.validateNotLoggedException(ex, HttpStatus.TOO_MANY_REQUESTS, ErrorCode.TOO_FREQUENT_INVITATIONS);
    }

    @Test
    public void sendInvitation_invitedByDifferentPlayer() {
        // Create a friendship where the other party is FRIEND_ID
        Friendship friend = Friendship.builder()
                .friendshipId(UUID.randomUUID())
                .friend1(USER_ID)
                .friend2(FRIEND_ID)
                .build();
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(List.of(friend));
        given(lobbyDao.findByUserIdValidated(USER_ID)).willReturn(lobby);
        given(lobby.getInvitations()).willReturn(CollectionUtils.toList(invitation));
        given(invitation.getCharacterId()).willReturn(FRIEND_ID);
        given(invitation.getInvitorId()).willReturn(UUID.randomUUID());
        given(invitationFactory.create(USER_ID, FRIEND_ID)).willReturn(newInvitation);
        given(characterDao.findByIdValidated(USER_ID)).willReturn(new com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.SkyXploreCharacter(USER_ID, PLAYER_NAME));
        given(lobbyPlayerToResponseConverter.convertInvitation(newInvitation)).willReturn(lobbyPlayerResponse);

        underTest.invite(USER_ID, FRIEND_ID);

        assertThat(lobby.getInvitations()).containsExactlyInAnyOrder(invitation, newInvitation);

        then(lobbyWebSocketHandler).should().sendEvent(any(Collection.class), eq(WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED), eq(lobbyPlayerResponse));
        then(invitationWebSocketHandler).should().sendEvent(FRIEND_ID, WebSocketEventName.SKYXPLORE_MAIN_MENU_INVITATION, InvitationMessage.builder().senderName(PLAYER_NAME).senderId(USER_ID).build());
    }

    @Test
    public void sendInvitation_lastInvitationNotTooRecent() {
        // Create a friendship where the other party is FRIEND_ID
        Friendship friend = Friendship.builder()
                .friendshipId(UUID.randomUUID())
                .friend1(USER_ID)
                .friend2(FRIEND_ID)
                .build();
        given(friendshipDao.getByFriendId(USER_ID)).willReturn(List.of(friend));
        given(lobbyDao.findByUserIdValidated(USER_ID)).willReturn(lobby);
        given(lobby.getInvitations()).willReturn(CollectionUtils.toList(invitation));
        given(invitation.getCharacterId()).willReturn(FRIEND_ID);
        given(invitation.getInvitorId()).willReturn(USER_ID);
        given(invitation.getInvitationTime()).willReturn(CURRENT_DATE.minusSeconds(FLOODING_LIMIT_SECONDS));
        given(dateTimeUtil.getCurrentDateTime()).willReturn(CURRENT_DATE);
        given(characterDao.findByIdValidated(USER_ID)).willReturn(new com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.SkyXploreCharacter(USER_ID, PLAYER_NAME));
        given(lobbyPlayerToResponseConverter.convertInvitation(invitation)).willReturn(lobbyPlayerResponse);

        underTest.invite(USER_ID, FRIEND_ID);

        assertThat(lobby.getInvitations()).containsExactlyInAnyOrder(invitation);

        then(lobbyWebSocketHandler).should().sendEvent(any(Collection.class), eq(WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED), eq(lobbyPlayerResponse));
        then(invitationWebSocketHandler).should().sendEvent(FRIEND_ID, WebSocketEventName.SKYXPLORE_MAIN_MENU_INVITATION, InvitationMessage.builder().senderName(PLAYER_NAME).senderId(USER_ID).build());
    }

    @Test
    public void inviteDirectly_forbiddenOperation() {
        given(lobby.getType()).willReturn(LobbyType.LOAD_GAME);

        Throwable ex = catchThrowable(() -> underTest.inviteDirectly(USER_ID, FRIEND_ID, lobby));

        ExceptionValidator.validateNotLoggedException(ex, HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION);
    }
}