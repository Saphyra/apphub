package com.github.saphyra.apphub.service.feature.skyxplore.game.service.chat.create;

import com.github.saphyra.apphub.api.feature.skyxplore.request.CreateChatRoomRequest;
import com.github.saphyra.apphub.api.feature.skyxplore.response.game.ChatRoomResponse;
import com.github.saphyra.apphub.lib.common_domain.WebSocketEventName;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.chat.ChatRoom;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateChatRoomService {
    private final ChatRoomFactory chatRoomFactory;
    private final GameCache gameCache;
    private final SkyXploreGameMainWebSocketHandler webSocketHandler;
    private final CreateChatRoomRequestValidator createChatRoomRequestValidator;

    public void createChatRoom(UUID userId, CreateChatRoomRequest request) {
        Game game = gameCache.findByUserIdValidated(userId);

        createChatRoomRequestValidator.validate(request, game);

        ChatRoom chatRoom = chatRoomFactory.create(userId, request.getRoomTitle(), request.getMembers());

        game.getChat()
            .addRoom(chatRoom);

        ChatRoomResponse payload = new ChatRoomResponse(chatRoom.getId(), request.getRoomTitle());

        webSocketHandler.sendEvent(chatRoom.getMembers(), WebSocketEventName.SKYXPLORE_GAME_CHAT_ROOM_CREATED, payload);
    }
}
