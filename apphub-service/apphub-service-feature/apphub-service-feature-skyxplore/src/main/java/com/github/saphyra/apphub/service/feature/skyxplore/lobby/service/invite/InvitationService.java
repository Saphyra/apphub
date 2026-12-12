package com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.invite;

import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyInvitationWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.friend.friendship.dao.FriendshipDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Invitation;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyType;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.player.LobbyPlayerToResponseConverter;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
@Builder
public class InvitationService {
    private final LobbyDao lobbyDao;
    private final InvitationFactory invitationFactory;
    private final DateTimeUtil dateTimeUtil;
    private final CharacterDao characterDao;
    private final SkyXploreLobbyInvitationWebSocketHandler invitationWebSocketHandler;
    private final SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;
    private final FriendshipDao friendshipDao;
    private final LobbyPlayerToResponseConverter lobbyPlayerToResponseConverter;
    private final int floodingLimitSeconds;

    public InvitationService(
        LobbyDao lobbyDao,
        InvitationFactory invitationFactory,
        DateTimeUtil dateTimeUtil,
        CharacterDao characterDao,
        SkyXploreLobbyInvitationWebSocketHandler invitationWebSocketHandler,
        SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler,
        FriendshipDao friendshipDao,
        LobbyPlayerToResponseConverter lobbyPlayerToResponseConverter,
        @Value("${lobby.invitation.floodingLimitSeconds}") int floodingLimitSeconds
    ) {
        this.lobbyDao = lobbyDao;
        this.invitationFactory = invitationFactory;
        this.dateTimeUtil = dateTimeUtil;
        this.characterDao = characterDao;
        this.invitationWebSocketHandler = invitationWebSocketHandler;
        this.lobbyWebSocketHandler = lobbyWebSocketHandler;
        this.friendshipDao = friendshipDao;
        this.lobbyPlayerToResponseConverter = lobbyPlayerToResponseConverter;
        this.floodingLimitSeconds = floodingLimitSeconds;
    }

    public void invite(UUID userId, UUID friendId) {
        boolean friends = friendshipDao.getByFriendId(userId)
            .stream()
            .anyMatch(friendship -> friendship.getOtherId(userId).equals(friendId));
        if (!friends) {
            throw ExceptionFactory.notLoggedException(HttpStatus.PRECONDITION_FAILED, userId + " is not a friend of " + friendId);
        }

        Lobby lobby = lobbyDao.findByUserIdValidated(userId);

        Optional<Invitation> existingInvitation = lobby.getInvitations()
            .stream()
            .filter(invitation -> invitation.getCharacterId().equals(friendId))
            .filter(invitation -> invitation.getInvitorId().equals(userId))
            .max(Comparator.comparing(Invitation::getInvitationTime));

        if (existingInvitation.isPresent()) {
            Invitation invitation = existingInvitation.get();
            LocalDateTime localDateTime = dateTimeUtil.getCurrentDateTime()
                .minusSeconds(floodingLimitSeconds);
            if (invitation.getInvitationTime().isAfter(localDateTime)) {
                throw ExceptionFactory.notLoggedException(HttpStatus.TOO_MANY_REQUESTS, ErrorCode.TOO_FREQUENT_INVITATIONS, userId + " cannot invite " + friendId + " again yet.");
            }
        }

        inviteDirectly(userId, friendId, lobby);
    }

    public void inviteDirectly(UUID senderId, UUID characterId, Lobby lobby) {
        if (LobbyType.LOAD_GAME == lobby.getType() && !lobby.getExpectedPlayers().contains(characterId)) {
            throw ExceptionFactory.notLoggedException(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN_OPERATION, characterId + " is not an expected player of LOAD_GAME lobby " + lobby.getLobbyId());
        }

        Invitation invitation = lobby.getInvitations()
            .stream()
            .filter(i -> i.getInvitorId().equals(senderId))
            .filter(i -> i.getCharacterId().equals(characterId))
            .findAny()
            .orElseGet(() -> {
                Invitation i = invitationFactory.create(senderId, characterId);
                lobby.getInvitations()
                    .add(i);
                return i;
            });

        lobbyWebSocketHandler.sendEvent(lobby.getPlayers().keySet(), WebSocketEventName.SKYXPLORE_LOBBY_PLAYER_MODIFIED, lobbyPlayerToResponseConverter.convertInvitation(invitation));

        InvitationMessage invitationMessage = InvitationMessage.builder()
            .senderId(senderId)
            .senderName(characterDao.findByIdValidated(senderId).getName())
            .build();
        invitationWebSocketHandler.sendEvent(characterId, WebSocketEventName.SKYXPLORE_MAIN_MENU_INVITATION, invitationMessage);
    }
}
