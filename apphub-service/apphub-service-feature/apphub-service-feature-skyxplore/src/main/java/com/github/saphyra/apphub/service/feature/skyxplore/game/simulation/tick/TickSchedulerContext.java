package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.tick;

import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.SleepService;
import com.github.saphyra.apphub.lib.error_report.ErrorReporterService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameModelConverter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Getter
class TickSchedulerContext {
    private final List<TickTask> tickTasks;
    private final SleepService sleepService;
    private final DateTimeUtil dateTimeUtil;
    private final GameProperties gameProperties;
    private final ErrorReporterService errorReporterService;
    private final GameModelConverter gameModelConverter;
}
