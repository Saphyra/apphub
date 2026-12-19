package com.github.saphyra.apphub.service.platform.monitoring.service.aggregation;

import com.github.saphyra.apphub.api.platform.monitoring.model.MetricDataType;
import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.concurrency.ExecutorServiceBean;
import com.github.saphyra.apphub.service.platform.monitoring.dao.metric_data.MetricData;
import com.github.saphyra.apphub.service.platform.monitoring.dao.metric_data.MetricDataDao;
import com.github.saphyra.apphub.service.platform.monitoring.dao.metric_data.MetricDataDaoSelector;
import com.github.saphyra.apphub.service.platform.monitoring.dao.metric_data.MetricDataFactory;
import com.github.saphyra.apphub.service.platform.monitoring.service.aggregation.data_provider.MetricAggregationDataProvider;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@Slf4j
public class MetricAggregationService {
    private final Map<MetricDataType, MetricAggregationDataProvider> aggregationDataProviders;
    private final MetricDataDaoSelector metricDataDaoSelector;
    private final ExecutorServiceBean executorServiceBean;
    private final MetricDataFactory metricDataFactory;
    private final MetricPropertyAggregator metricPropertyAggregator;

    MetricAggregationService(
        List<MetricAggregationDataProvider> aggregationDataProviders,
        MetricDataDaoSelector metricDataDaoSelector,
        ExecutorServiceBean executorServiceBean,
        MetricPropertyAggregator metricPropertyAggregator,
        MetricDataFactory metricDataFactory
    ) {
        this.aggregationDataProviders = aggregationDataProviders.stream()
            .collect(Collectors.toMap(MetricAggregationDataProvider::getType, data -> data));
        this.metricDataDaoSelector = metricDataDaoSelector;
        this.executorServiceBean = executorServiceBean;
        this.metricDataFactory = metricDataFactory;
        this.metricPropertyAggregator = metricPropertyAggregator;
    }

    @Transactional
    public void aggregate(MetricDataType sourcePrecision) {
        log.info("Aggregating metrics for source precision: {}", sourcePrecision);
        MetricAggregationDataProvider dataProvider = aggregationDataProviders.get(sourcePrecision);
        MetricDataType targetPrecision = dataProvider.getResultType();
        log.info("Target precision: {}", targetPrecision);

        MetricDataDao sourceMetricDataDao = metricDataDaoSelector.selectDao(sourcePrecision);
        MetricDataDao targetMetricDataDao = metricDataDaoSelector.selectDao(targetPrecision);
        log.info("Source DAO: {}, target DAO: {}", sourceMetricDataDao.getClass().getSimpleName(), targetMetricDataDao.getClass().getSimpleName());

        LocalDateTime oldestRecordTimestamp = sourceMetricDataDao.findOldest(sourcePrecision)
            .map(metricData -> {
                log.info("Oldest record: {}", metricData);
                return metricData;
            })
            .map(MetricData::getTimestamp)
            .orElse(LocalDateTime.MAX);
        LocalDateTime expirationEnd = dataProvider.getExpirationTime();
        LocalDateTime expirationStart = dataProvider.step(expirationEnd);
        log.info("Oldest record timestamp: {}, expirationStart: {}, expirationEnd: {}", oldestRecordTimestamp, expirationStart, expirationEnd);
        while (expirationEnd.isAfter(oldestRecordTimestamp)) {
            //Map<<MetricId, Service>, List<MetricDataToAggregate>>
            Map<BiWrapper<UUID, String>, List<MetricData>> metrics = sourceMetricDataDao.getByTypeBetween(sourcePrecision, expirationStart, expirationEnd)
                .stream()
                .collect(Collectors.groupingBy(metricData -> new BiWrapper<>(metricData.getMetricId(), metricData.getService())));

            log.info("Aggregating {} metric of type {} between {} and {}", metrics.size(), sourcePrecision, expirationStart, expirationEnd);

            LocalDateTime timestamp = expirationEnd;
            executorServiceBean.processCollectionWithWait(
                metrics.entrySet(),
                entry -> aggregate(sourceMetricDataDao, targetMetricDataDao, dataProvider, timestamp, entry.getKey().getEntity1(), entry.getKey().getEntity2(), entry.getValue())
            );

            expirationEnd = expirationStart;
            expirationStart = dataProvider.step(expirationStart);
        }

        log.info("{} aggregation finished. Oldest record timestamp: {}, expirationStart: {}, expirationEnd: {}", sourcePrecision, oldestRecordTimestamp, expirationStart, expirationEnd);
    }

    private Void aggregate(MetricDataDao sourceMetricDataDao, MetricDataDao targetMetricDataDao, MetricAggregationDataProvider dataProvider, LocalDateTime timestamp, UUID metricId, String service, List<MetricData> metrics) {
        log.info("Aggregating {} metric of type {} for metricId {} and service {} to timestamp: {}", metrics.size(), dataProvider.getType(), metricId, service, timestamp);
        Map<String, Double> aggregatedProperties = metricPropertyAggregator.aggregateProperties(metricId, metrics);
        MetricData aggregated = metricDataFactory.create(metricId, service, timestamp, dataProvider.getResultType(), aggregatedProperties);

        targetMetricDataDao.save(aggregated);
        sourceMetricDataDao.deleteAll(metrics);
        log.info("Aggregated {} metrics for metricId {} and service {} to timestamp: {}", metrics.size(), metricId, service, timestamp);

        return null;
    }
}
