package com.github.saphyra.apphub.service.feature.skyxplore.game.service;

import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.SkyXploreGameMainWebSocketHandler;
import com.github.saphyra.apphub.service.feature.skyxplore.common.ws.game.main.service.GamePlayerDisconnectedService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ExitFromGameServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();

    @Mock
    private SkyXploreGameMainWebSocketHandler webSocketHandler;

    @Mock
    private GamePlayerDisconnectedService gamePlayerDisconnectedService;

    @Mock
    private GameCache gameCache;

    @InjectMocks
    private ExitFromGameService underTest;

    @Mock
    private Game game;

    @Test
    public void exitFromGame() {
        given(gameCache.findByUserId(USER_ID)).willReturn(Optional.of(game));

        underTest.exitFromGame(USER_ID);

        verify(gamePlayerDisconnectedService).playerDisconnected(USER_ID, webSocketHandler);
        verify(gameCache).delete(game);
    }
}