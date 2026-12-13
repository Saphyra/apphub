package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBean;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBeanFactory;
import com.github.saphyra.apphub.lib.error_report.ErrorReporterService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.SaveGameService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.GameFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick.TickSchedulerLauncher;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.service.start_game.GameLoadedService;
import jakarta.annotation.PostConstruct;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.StopWatch;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class GameCreationService {
    private final ExecutorServiceBean executorServiceBean;
    private final GameLoadedService gameLoadedService;
    private final GameFactory gameFactory;
    private final GameCache gameCache;
    private final BlockingQueue<BiWrapper<SkyXploreGameCreationRequest, UUID>> requests;
    private final SaveGameService saveGameService;
    private final ErrorReporterService errorReporterService;
    private final TickSchedulerLauncher tickSchedulerLauncher;
    private final IdGenerator idGenerator;

    @Builder
    GameCreationService(
        GameLoadedService gameLoadedService,
        GameFactory gameFactory,
        GameCache gameCache,
        BlockingQueue<BiWrapper<SkyXploreGameCreationRequest, UUID>> requests,
        SaveGameService saveGameService,
        ExecutorServiceBeanFactory executorServiceBeanFactory,
        ErrorReporterService errorReporterService,
        TickSchedulerLauncher tickSchedulerLauncher,
        IdGenerator idGenerator
    ) {
        this.gameLoadedService = gameLoadedService;
        this.gameFactory = gameFactory;
        this.gameCache = gameCache;
        this.requests = requests;
        this.saveGameService = saveGameService;
        executorServiceBean = executorServiceBeanFactory.create(Executors.newFixedThreadPool(3));
        this.errorReporterService = errorReporterService;
        this.tickSchedulerLauncher = tickSchedulerLauncher;
        this.idGenerator = idGenerator;
    }

    public UUID queueCreation(SkyXploreGameCreationRequest request) {
        UUID gameId = idGenerator.randomUuid();

        requests.add(new BiWrapper<>(request, gameId));

        return gameId;
    }

    private void create(SkyXploreGameCreationRequest request, UUID gameId) {
        StopWatch stopWatch = StopWatch.createStarted();
        Game game = gameFactory.create(request, gameId);
        stopWatch.stop();
        log.info("Game {} created in {}ms for host {}", game.getGameId(), stopWatch.getTime(TimeUnit.MILLISECONDS), game.getHost());
        gameCache.save(game);
        saveGameService.save(game);
        tickSchedulerLauncher.launch(game);

        gameLoadedService.gameLoaded(gameId);
    }

    @PostConstruct
    void createGames() {
        new Thread(() -> {
            log.info("GameCreation Thread started.");
            while (true) {
                try {
                    BiWrapper<SkyXploreGameCreationRequest, UUID> biWrapper = requests.take();
                    executorServiceBean.execute(() -> create(biWrapper.getEntity1(), biWrapper.getEntity2()));
                } catch (Exception e) {
                    errorReporterService.report("GameCreation failed.", e);
                }
                //Sleeping is not necessary, because requests.take() blocks the thread until new item is put into the queue
            }
        }).start();
    }
}
