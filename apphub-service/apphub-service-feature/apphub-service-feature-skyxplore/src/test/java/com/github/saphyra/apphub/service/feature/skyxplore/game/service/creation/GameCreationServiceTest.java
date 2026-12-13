package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBeeaTestUtils;
import com.github.saphyra.apphub.lib.error_report.ErrorReporterService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.SaveGameService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.GameFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick.TickSchedulerLauncher;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game.GameLoadedService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class GameCreationServiceTest {
    private static final UUID GAME_ID = UUID.randomUUID();

    @Mock
    private GameLoadedService gameLoadedService;

    @Mock
    private GameFactory gameFactory;

    @Mock
    private GameCache gameCache;

    @Mock
    private SaveGameService saveGameService;

    @Mock
    private TickSchedulerLauncher tickSchedulerLauncher;

    private final BlockingQueue<BiWrapper<SkyXploreGameCreationRequest, UUID>> requests = new ArrayBlockingQueue<>(1);

    @Mock
    private ErrorReporterService errorReporterService;

    private GameCreationService underTest;

    @Mock
    private SkyXploreGameCreationRequest request;

    @Mock
    private Game game;

    @BeforeEach
    public void setUp() {
        underTest = GameCreationService.builder()
            .gameLoadedService(gameLoadedService)
            .gameFactory(gameFactory)
            .gameCache(gameCache)
            .requests(requests)
            .saveGameService(saveGameService)
            .executorServiceBeanFactory(ExecutorServiceBeeaTestUtils.createFactory(Mockito.mock(ErrorReporterService.class)))
            .errorReporterService(errorReporterService)
            .tickSchedulerLauncher(tickSchedulerLauncher)
            .build();
    }

    @Test
    public void create() throws InterruptedException {
        given(gameFactory.create(request, GAME_ID)).willReturn(game);

        underTest.createGames();

        requests.put(new BiWrapper<>(request, GAME_ID));

        verify(gameCache, timeout(1000)).save(game);

        then(gameLoadedService).should(timeout(1000)).gameLoaded(GAME_ID);
        verify(saveGameService).save(game);
        verify(tickSchedulerLauncher).launch(game);
    }
}