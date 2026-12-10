package com.github.saphyra.apphub.service.platform.monitoring.controller;

import com.github.saphyra.apphub.api.platform.monitoring.model.MetricDataType;
import com.github.saphyra.apphub.service.platform.monitoring.service.aggregation.ExpiredMetricCleanupService;
import com.github.saphyra.apphub.service.platform.monitoring.service.aggregation.MetricAggregationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
class MonitoringScheduler {
    private final MetricAggregationService metricAggregationService;
    private final ExpiredMetricCleanupService expiredMetricCleanupService;

    @Scheduled(cron = "${monitoring.interval.aggregateSecondMetrics}")
    void aggregateSecondMetrics() {
        log.info("{} metrics aggregation started", MetricDataType.SECOND);

        metricAggregationService.aggregate(MetricDataType.SECOND);
    }

    @Scheduled(cron = "${monitoring.interval.aggregateMinuteMetrics}")
    void aggregateMinuteMetrics() {
        log.info("{} metrics aggregation started", MetricDataType.MINUTE);

        metricAggregationService.aggregate(MetricDataType.MINUTE);
    }

    @Scheduled(cron = "${monitoring.interval.deleteExpiredMetrics}")
    void deleteExpiredMetrics() {
        log.info("Cleaning up expired metrics");

        expiredMetricCleanupService.cleanup();
    }
}
