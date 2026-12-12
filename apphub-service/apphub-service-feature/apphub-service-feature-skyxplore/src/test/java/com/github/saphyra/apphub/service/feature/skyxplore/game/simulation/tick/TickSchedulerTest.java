package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.GameModel;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.SleepService;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBeanFactory;
import com.github.saphyra.apphub.lib.error_report.ErrorReporterService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameModelConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameProgressDiff;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class TickSchedulerTest {
    private static final Long START_TIME_1 = 1L;
    private static final Long START_TIME_2 = 10L;
    private static final Long END_TIME_1 = 5L;
    private static final Long END_TIME_2 = 50L;
    private static final Integer TICK_TIME_MILLIS = 30;

    @Mock
    private Game game;

    @Mock
    private TickSchedulerContext context;

    @Mock
    private SleepService sleepServiceMock = new SleepService();

    private final SleepService sleepService = new SleepService();

    @Mock
    private DateTimeUtil dateTimeUtil;

    @Mock
    private GameProperties gameProperties;

    @Mock
    private ErrorReporterService errorReporterService;

    @Mock
    private GameModelConverter gameModelConverter;

    @InjectMocks
    private TickScheduler underTest;

    private EventLoop eventLoop;

    @Mock
    private TickTask tickTask;

    @Mock
    private GameProgressDiff progressDiff;

    @Mock
    private GameModel gameModel;

    @BeforeEach
    void setUp() {
        eventLoop = new EventLoop(new ExecutorServiceBeanFactory(errorReporterService));
    }

    @Test
    void run_exitWhenPausedGameIsTerminated() {
        given(context.getSleepService()).willReturn(sleepServiceMock);

        given(game.isTerminated())
            .willReturn(false)
            .willReturn(false)
            .willReturn(true);
        given(game.isGamePaused()).willReturn(true);

        underTest.run();

        then(sleepServiceMock).should(times(2)).sleep(100);
    }

    @Test
    void run_schedule() {
        given(context.getSleepService()).willReturn(sleepService);
        given(context.getDateTimeUtil()).willReturn(dateTimeUtil);
        given(context.getTickTasks()).willReturn(List.of(tickTask));
        given(context.getGameProperties()).willReturn(gameProperties);
        given(context.getGameModelConverter()).willReturn(gameModelConverter);
        given(gameProperties.getTickTimeMillis()).willReturn(TICK_TIME_MILLIS);
        given(game.getProgressDiff()).willReturn(progressDiff);
        given(gameModelConverter.convert(game)).willReturn(gameModel);

        given(game.isGamePaused()).willReturn(false);
        given(game.isTerminated())
            .willReturn(false)
            .willReturn(false)
            .willReturn(false)
            .willReturn(false)
            .willReturn(true);
        given(game.getEventLoop()).willReturn(eventLoop);

        given(dateTimeUtil.getCurrentTimeEpochMillis())
            .willReturn(START_TIME_1)
            .willReturn(END_TIME_1)
            .willReturn(START_TIME_2)
            .willReturn(END_TIME_2);
        given(tickTask.shouldProcess(game))
            .willReturn(true)
            .willReturn(false);

        underTest.run();

        sleepService.sleep(1000);

        then(game).should(times(2)).tick();
        then(progressDiff).should(times(2)).save(gameModel);
        then(tickTask).should().process(game);
    }
}