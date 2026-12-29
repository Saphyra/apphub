package com.github.saphyra.apphub.lib.monitoring.core;

import com.github.saphyra.apphub.lib.common_util.SleepService;
import com.github.saphyra.apphub.lib.monitoring.util.InMemoryDaoMonitor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class MonitoringReportSchedulerTest {
    @Mock
    private CollectedMetricSender collectedMetricSender;

    @Mock
    private InMemoryDaoMonitor inMemoryDaoMonitor;

    @Mock
    private SleepService sleepService;

    @InjectMocks
    private MonitoringReportScheduler underTest;

    @Test
    void reportInMemoryDaoStatus() {
        underTest.reportInMemoryDaoStatus();

        then(inMemoryDaoMonitor).should().report();
    }

    @Test
    void sendCollectedMetrics() {
        underTest.sendCollectedMetrics();

        then(collectedMetricSender).should().sendCollectedMetrics();
        then(sleepService).should().sleep(500L);
    }
}