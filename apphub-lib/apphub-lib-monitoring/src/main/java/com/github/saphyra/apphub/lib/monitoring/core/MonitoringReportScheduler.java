package com.github.saphyra.apphub.lib.monitoring.core;

import com.github.saphyra.apphub.lib.common_util.SleepService;
import com.github.saphyra.apphub.lib.monitoring.util.InMemoryDaoMonitor;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@Builder
class MonitoringReportScheduler {
    private final CollectedMetricSender collectedMetricSender;
    private final InMemoryDaoMonitor inMemoryDaoMonitor;
    private final SleepService sleepService;

    @Scheduled(cron = "${interval.monitoring.reportInMemoryDaoStatus}")
    void reportInMemoryDaoStatus() {
        log.debug("Reporting InMemoryDao status");
        inMemoryDaoMonitor.report();
    }

    @Scheduled(cron = "${interval.monitoring.sendCollectedMetrics}")
    void sendCollectedMetrics() {
        log.debug("Sending collected metrics");
        sleepService.sleep(500); //Make sure the report happens after the memory is reported
        collectedMetricSender.sendCollectedMetrics();
    }
}
