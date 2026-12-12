package com.github.saphyra.apphub.service.feature.skyxplore.game.service.chat;

import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreCharacterModel;
import com.github.saphyra.apphub.api.feature.skyxplore.request.CreateChatRoomRequest;
import com.github.saphyra.apphub.api.feature.skyxplore.response.game.ChatRoomResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.server.game.platform.SkyXploreGameChatController;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.chat.create.CreateChatRoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@Slf4j
@RequiredArgsConstructor
public class SkyXploreGameChatControllerImpl implements SkyXploreGameChatController {
    private final GameCache gameCache;
    private final CreateChatRoomService createChatRoomService;
    private final LeaveChatRoomService leaveChatRoomService;

    @Override
    public List<SkyXploreCharacterModel> getPlayers(Boolean excludeSelf, AccessToken accessToken) {
        log.info("{} wants to know the players of game.", accessToken.getUserId());
        return gameCache.findByUserIdValidated(accessToken.getUserId())
            .getPlayers()
            .values()
            .stream()
            .filter(player -> !player.isAi())
            .filter(Player::isConnected)
            .filter(player -> !excludeSelf || !player.getUserId().equals(accessToken.getUserId()))
            .map(player -> SkyXploreCharacterModel.builder()
                .id(player.getUserId())
                .name(player.getPlayerName())
                .build()
            )
            .collect(Collectors.toList());
    }

    @Override
    public void createChatRoom(CreateChatRoomRequest request, AccessToken accessToken) {
        log.info("{} wants to create a chat room for members {}", accessToken.getUserId(), request.getMembers());
        createChatRoomService.createChatRoom(accessToken.getUserId(), request);
    }

    @Override
    public void leaveChatRoom(String roomId, AccessToken accessToken) {
        log.info("{} wants to leave room {}", accessToken.getUserId(), roomId);
        leaveChatRoomService.leave(accessToken.getUserId(), roomId);
    }

    @Override
    public List<ChatRoomResponse> getChatRooms(AccessToken accessToken) {
        log.info("{} wants to know his chat rooms.", accessToken.getUserId());

        return gameCache.findByUserIdValidated(accessToken.getUserId())
            .getChat()
            .getRooms()
            .stream()
            .filter(chatRoom -> chatRoom.getMembers().contains(accessToken.getUserId()))
            .map(chatRoom -> ChatRoomResponse.builder()
                .roomId(chatRoom.getId())
                .roomTitle(chatRoom.getRoomTitle())
                .build())
            .collect(Collectors.toList());
    }
}
