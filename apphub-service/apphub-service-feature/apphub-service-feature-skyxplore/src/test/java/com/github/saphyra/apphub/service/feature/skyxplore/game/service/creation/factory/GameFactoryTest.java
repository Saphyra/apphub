package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory;

import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreGameSettings;
import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.lib.common_util.collection.CollectionUtils;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.Alliance;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.chat.Chat;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.GameDataFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.player.AiFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.player.PlayerFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoop;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoopFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
public class GameFactoryTest {
    private static final UUID ALLIANCE_ID = UUID.randomUUID();
    private static final String ALLIANCE_NAME = "alliance-name";
    private static final UUID GAME_ID = UUID.randomUUID();
    private static final UUID HOST = UUID.randomUUID();
    private static final String GAME_NAME = "game-name";
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID AI_PLAYER_ID = UUID.randomUUID();

    @Mock
    private ChatFactory chatFactory;

    @Mock
    private EventLoopFactory eventLoopFactory;

    @Mock
    private PlayerFactory playerFactory;

    @Mock
    private AiFactory aiFactory;

    @Mock
    private GameDataFactory gameDataFactory;

    @InjectMocks
    private GameFactory underTest;

    @Mock
    private Player player;

    @Mock
    private Player aiPlayer;

    @Mock
    private Alliance alliance;

    @Mock
    private Chat chat;

    @Mock
    private EventLoop eventLoop;

    @Mock
    private GameData gameData;

    @Test
    public void create() {
        SkyXploreGameSettings settings = SkyXploreGameSettings.builder()
            .build();
        Map<UUID, UUID> members = Map.of(USER_ID, ALLIANCE_ID);
        Map<UUID, String> alliances = Map.of(ALLIANCE_ID, ALLIANCE_NAME);
        SkyXploreGameCreationRequest request = SkyXploreGameCreationRequest.builder()
            .players(members)
            .alliances(alliances)
            .settings(settings)
            .host(HOST)
            .gameName(GAME_NAME)
            .build();

        given(aiPlayer.getUserId()).willReturn(AI_PLAYER_ID);

        Map<UUID, Player> players = CollectionUtils.singleValueMap(USER_ID, player);
        given(playerFactory.create(GAME_ID, members)).willReturn(players);
        given(aiFactory.generateAis(GAME_ID, request)).willReturn(List.of(aiPlayer));
        Map<UUID, Alliance> allianceMap = Map.of(ALLIANCE_ID, alliance);

        given(gameDataFactory.create(GAME_ID, players.values(), alliances, settings)).willReturn(gameData);

        given(chatFactory.create(members)).willReturn(chat);
        given(eventLoopFactory.create()).willReturn(eventLoop);

        Game result = underTest.create(request, GAME_ID);

        assertThat(result.getGameId()).isEqualTo(GAME_ID);
        assertThat(result.getHost()).isEqualTo(HOST);
        assertThat(result.getPlayers())
            .containsEntry(USER_ID, player)
            .containsEntry(AI_PLAYER_ID, aiPlayer);
        assertThat(result.getData()).isEqualTo(gameData);
        assertThat(result.getChat()).isEqualTo(chat);
        assertThat(result.getGameName()).isEqualTo(GAME_NAME);
        assertThat(result.getEventLoop()).isEqualTo(eventLoop);
        assertThat(result.getMarkedForDeletion()).isFalse();
    }
}