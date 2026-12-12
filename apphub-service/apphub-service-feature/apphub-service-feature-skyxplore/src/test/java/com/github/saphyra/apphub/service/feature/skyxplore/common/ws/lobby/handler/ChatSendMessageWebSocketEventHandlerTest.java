package com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.handler;

import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.SkyXploreCharacter;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEvent;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.ValidationUtil;
import com.github.saphyra.apphub.lib.common_util.collection.CollectionUtils;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.lobby.SkyXploreLobbyWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.Lobby;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyDao;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.dao.LobbyPlayer;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.utils.LobbyConstants;
import com.github.saphyra.apphub.test.common.ExceptionValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
public class ChatSendMessageWebSocketEventHandlerTest {
    private static final UUID FROM = UUID.randomUUID();
    private static final UUID MEMBER_ID = UUID.randomUUID();
    private static final String PLAYER_NAME = "player-name";
    private static final Object EVENT_PAYLOAD = "event-payload";
    private static final long CREATED_AT = 3432L;

    @Mock
    private LobbyDao lobbyDao;

    @Mock
    private CharacterDao characterDao;

    @Mock
    private SkyXploreLobbyWebSocketHandler lobbyWebSocketHandler;

    @Mock
    private DateTimeUtil dateTimeUtil;

    @InjectMocks
    private ChatSendMessageWebSocketEventHandler underTest;

    @Mock
    private Lobby lobby;

    @Mock
    private LobbyPlayer lobbyPlayer;

    @Mock
    private SkyXploreCharacter characterModel;

    @Mock
    private WebSocketEvent receivedEvent;

    @Test
    public void canHandle_sendMessageEvent() {
        assertThat(underTest.canHandle(WebSocketEventName.SKYXPLORE_LOBBY_CHAT_SEND_MESSAGE)).isTrue();
    }

    @Test
    public void canHandle_otherEvent() {
        assertThat(underTest.canHandle(WebSocketEventName.SKYXPLORE_GAME_USER_LEFT)).isFalse();
    }

    @Test
    void handle_messageTooLong() {
        given(receivedEvent.getPayload()).willReturn(Stream.generate(() -> "a").limit(LobbyConstants.MAX_CHAT_MESSAGE_LENGTH + 1).collect(Collectors.joining()));

        ExceptionValidator.validateInvalidParam(() -> underTest.handle(FROM, receivedEvent, lobbyWebSocketHandler), "message", ValidationUtil.TOO_LONG);
    }

    @Test
    public void handle() {
        given(lobbyDao.findByUserIdValidated(FROM)).willReturn(lobby);
        Map<UUID, LobbyPlayer> players = CollectionUtils.singleValueMap(MEMBER_ID, lobbyPlayer);
        given(lobby.getPlayers()).willReturn(players);
        given(characterDao.findByIdValidated(FROM)).willReturn(characterModel);
        given(characterModel.getName()).willReturn(PLAYER_NAME);
        given(receivedEvent.getPayload()).willReturn(EVENT_PAYLOAD);
        given(dateTimeUtil.getCurrentTimeEpochMillis()).willReturn(CREATED_AT);

        underTest.handle(FROM, receivedEvent, lobbyWebSocketHandler);

        ArgumentCaptor<ChatSendMessageWebSocketEventHandler.Message> argumentCaptor = ArgumentCaptor.forClass(ChatSendMessageWebSocketEventHandler.Message.class);
        then(lobbyWebSocketHandler).should().sendEvent(eq(players.keySet()), eq(WebSocketEventName.SKYXPLORE_LOBBY_CHAT_SEND_MESSAGE), argumentCaptor.capture());

        ChatSendMessageWebSocketEventHandler.Message payload = argumentCaptor.getValue();
        assertThat(payload.getSenderId()).isEqualTo(FROM);
        assertThat(payload.getSenderName()).isEqualTo(PLAYER_NAME);
        assertThat(payload.getMessage()).isEqualTo(EVENT_PAYLOAD);
        assertThat(payload.getCreatedAt()).isEqualTo(CREATED_AT);
    }
}